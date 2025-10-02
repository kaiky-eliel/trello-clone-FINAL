// Global variables
let authToken = localStorage.getItem('authToken');
let currentUser = JSON.parse(localStorage.getItem('currentUser') || 'null');
let currentBoard = null;
let currentListForCard = null;

// API Base URL
const API_BASE_URL = '/api';

// DOM Elements
const authModal = document.getElementById('auth-modal');
const authForm = document.getElementById('auth-form');
const authTitle = document.getElementById('auth-title');
const emailGroup = document.getElementById('email-group');
const switchToRegister = document.getElementById('switch-to-register');
const logoutBtn = document.getElementById('logout-btn');
const boardsSection = document.getElementById('boards-section');
const boardDetailSection = document.getElementById('board-detail-section');
const boardsContainer = document.getElementById('boards-container');
const listsContainer = document.getElementById('lists-container');
const loading = document.getElementById('loading');

// Initialize app
document.addEventListener('DOMContentLoaded', function() {
    initializeApp();
    setupEventListeners();
});

function initializeApp() {
    if (authToken && currentUser) {
        showBoardsSection();
        loadBoards();
    } else {
        showAuthModal();
    }
}

function setupEventListeners() {
    // Auth form
    authForm.addEventListener('submit', handleAuthSubmit);
    switchToRegister.addEventListener('click', toggleAuthMode);
    
    // Navigation
    logoutBtn.addEventListener('click', logout);
    document.getElementById('back-to-boards-btn').addEventListener('click', showBoardsSection);
    
    // Board actions
    document.getElementById('create-board-btn').addEventListener('click', () => openModal('create-board-modal'));
    document.getElementById('create-board-form').addEventListener('submit', handleCreateBoard);
    
    // List actions
    document.getElementById('create-list-btn').addEventListener('click', () => openModal('create-list-modal'));
    document.getElementById('create-list-form').addEventListener('submit', handleCreateList);
    
    // Card actions
    document.getElementById('create-card-form').addEventListener('submit', handleCreateCard);
    
    // Close modals when clicking outside
    document.addEventListener('click', function(e) {
        if (e.target.classList.contains('modal')) {
            closeModal(e.target.id);
        }
    });
}

// Authentication functions
function showAuthModal() {
    authModal.classList.add('show');
    boardsSection.style.display = 'none';
    boardDetailSection.style.display = 'none';
}

function hideAuthModal() {
    authModal.classList.remove('show');
}

function toggleAuthMode(e) {
    e.preventDefault();
    const isLogin = authTitle.textContent === 'Entrar';
    
    if (isLogin) {
        authTitle.textContent = 'Cadastrar';
        emailGroup.style.display = 'block';
        document.querySelector('#auth-form button').textContent = 'Cadastrar';
        switchToRegister.innerHTML = 'Já tem conta? <a href="#">Entre</a>';
        document.getElementById('email').required = true;
    } else {
        authTitle.textContent = 'Entrar';
        emailGroup.style.display = 'none';
        document.querySelector('#auth-form button').textContent = 'Entrar';
        switchToRegister.innerHTML = 'Não tem conta? <a href="#">Cadastre-se</a>';
        document.getElementById('email').required = false;
    }
}

async function handleAuthSubmit(e) {
    e.preventDefault();
    const formData = new FormData(authForm);
    const isLogin = authTitle.textContent === 'Entrar';
    
    const data = {
        username: formData.get('username'),
        password: formData.get('password')
    };
    
    if (!isLogin) {
        data.email = formData.get('email');
    }
    
    try {
        showLoading();
        const endpoint = isLogin ? '/auth/login' : '/auth/register';
        const response = await fetch(API_BASE_URL + endpoint, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify(data)
        });
        
        const result = await response.json();
        
        if (response.ok) {
            if (isLogin) {
                authToken = result.accessToken;
                currentUser = {
                    id: result.id,
                    username: result.username,
                    email: result.email
                };
                localStorage.setItem('authToken', authToken);
                localStorage.setItem('currentUser', JSON.stringify(currentUser));
                
                hideAuthModal();
                showBoardsSection();
                loadBoards();
                showToast('Login realizado com sucesso!', 'success');
            } else {
                showToast('Cadastro realizado com sucesso! Faça login.', 'success');
                toggleAuthMode(e);
            }
        } else {
            showToast(result.message || 'Erro na autenticação', 'error');
        }
    } catch (error) {
        showToast('Erro de conexão', 'error');
    } finally {
        hideLoading();
    }
}

function logout() {
    authToken = null;
    currentUser = null;
    localStorage.removeItem('authToken');
    localStorage.removeItem('currentUser');
    showAuthModal();
    authForm.reset();
}

// Navigation functions
function showBoardsSection() {
    boardsSection.style.display = 'block';
    boardDetailSection.style.display = 'none';
    loadBoards();
}

function showBoardDetailSection(board) {
    currentBoard = board;
    document.getElementById('board-title').textContent = board.name;
    boardsSection.style.display = 'none';
    boardDetailSection.style.display = 'block';
    loadLists(board.id);
}

// API functions
async function apiRequest(endpoint, options = {}) {
    const config = {
        headers: {
            'Content-Type': 'application/json',
            ...options.headers
        },
        ...options
    };
    
    if (authToken) {
        config.headers.Authorization = `Bearer ${authToken}`;
    }
    
    const response = await fetch(API_BASE_URL + endpoint, config);
    
    if (response.status === 401) {
        logout();
        throw new Error('Sessão expirada');
    }
    
    return response;
}

// Board functions
async function loadBoards() {
    try {
        showLoading();
        const response = await apiRequest('/boards');
        let boards = await response.json();

        // Corrige para lidar com diferentes formatos de resposta
        if (boards && boards.boards) {
            boards = boards.boards;
        }
        if (!Array.isArray(boards)) {
            boards = [boards];
        }

        if (!boards || boards.length === 0) {
            showToast('Nenhum quadro encontrado. Crie o primeiro!', 'info');
        } else {
            renderBoards(boards);
        }
    } catch (error) {
        console.error('Erro em loadBoards:', error);
        showToast('Erro ao carregar quadros', 'error');
    } finally {
        hideLoading();
    }
}

function renderBoards(boards) {
    boardsContainer.innerHTML = '';
    
    boards.forEach(board => {
        const boardCard = document.createElement('div');
        boardCard.className = 'board-card';
        boardCard.innerHTML = `
            <h3>${board.name}</h3>
            <p>${board.description || 'Sem descrição'}</p>
        `;
        boardCard.addEventListener('click', () => showBoardDetailSection(board));
        boardsContainer.appendChild(boardCard);
    });
}

async function handleCreateBoard(e) {
    e.preventDefault();
    const formData = new FormData(e.target);
    
    const data = {
        name: formData.get('name'),
        description: formData.get('description')
    };
    
    try {
        showLoading();
        const response = await apiRequest('/boards', {
            method: 'POST',
            body: JSON.stringify(data)
        });
        
        if (response.ok) {
            closeModal('create-board-modal');
            e.target.reset();
            loadBoards();
            showToast('Quadro criado com sucesso!', 'success');
        } else {
            const error = await response.json();
            showToast(error.message || 'Erro ao criar quadro', 'error');
        }
    } catch (error) {
        showToast('Erro de conexão', 'error');
    } finally {
        hideLoading();
    }
}

// List functions
async function loadLists(boardId) {
    try {
        showLoading();
        const response = await apiRequest(`/boards/${boardId}/lists`);
        const lists = await response.json();
        
        renderLists(lists);
    } catch (error) {
        showToast('Erro ao carregar listas', 'error');
    } finally {
        hideLoading();
    }
}

function renderLists(lists) {
    listsContainer.innerHTML = '';
    
    lists.forEach(list => {
        const listElement = document.createElement('div');
        listElement.className = 'list';
        listElement.innerHTML = `
            <div class="list-header">
                <h3 class="list-title">${list.name}</h3>
                <div class="list-actions">
                    <button class="btn btn-danger btn-small" onclick="deleteList('${list.id}')">Excluir</button>
                </div>
            </div>
            <div class="cards-container" id="cards-${list.id}">
                <!-- Cards will be loaded here -->
            </div>
            <button class="add-card-btn" onclick="openCreateCardModal('${list.id}')">
                + Adicionar cartão
            </button>
        `;
        listsContainer.appendChild(listElement);
        
        loadCards(list.id);
    });
}

async function handleCreateList(e) {
    e.preventDefault();
    const formData = new FormData(e.target);
    
    const data = {
        name: formData.get('name'),
        position: 0
    };
    
    try {
        showLoading();
        const response = await apiRequest(`/boards/${currentBoard.id}/lists`, {
            method: 'POST',
            body: JSON.stringify(data)
        });
        
        if (response.ok) {
            closeModal('create-list-modal');
            e.target.reset();
            loadLists(currentBoard.id);
            showToast('Lista criada com sucesso!', 'success');
        } else {
            const error = await response.json();
            showToast(error.message || 'Erro ao criar lista', 'error');
        }
    } catch (error) {
        showToast('Erro de conexão', 'error');
    } finally {
        hideLoading();
    }
}

async function deleteList(listId) {
    if (!confirm('Tem certeza que deseja excluir esta lista?')) {
        return;
    }
    
    try {
        showLoading();
        const response = await apiRequest(`/boards/${currentBoard.id}/lists/${listId}`, {
            method: 'DELETE'
        });
        
        if (response.ok) {
            loadLists(currentBoard.id);
            showToast('Lista excluída com sucesso!', 'success');
        } else {
            showToast('Erro ao excluir lista', 'error');
        }
    } catch (error) {
        showToast('Erro de conexão', 'error');
    } finally {
        hideLoading();
    }
}

// Card functions
async function loadCards(listId) {
    try {
        const response = await apiRequest(`/lists/${listId}/cards`);
        const cards = await response.json();
        
        renderCards(listId, cards);
    } catch (error) {
        console.error('Erro ao carregar cartões:', error);
    }
}

function renderCards(listId, cards) {
    const cardsContainer = document.getElementById(`cards-${listId}`);
    cardsContainer.innerHTML = '';
    
    cards.forEach(card => {
        const cardElement = document.createElement('div');
        cardElement.className = 'card';
        cardElement.innerHTML = `
            <div class="card-title">${card.title}</div>
            <div class="card-description">${card.description || ''}</div>
            <span class="card-status status-${card.status.toLowerCase().replace('_', '-')}">${getStatusLabel(card.status)}</span>
        `;
        cardsContainer.appendChild(cardElement);
    });
}

function getStatusLabel(status) {
    const labels = {
        'TODO': 'A Fazer',
        'IN_PROGRESS': 'Em Andamento',
        'DONE': 'Concluído'
    };
    return labels[status] || status;
}

function openCreateCardModal(listId) {
    currentListForCard = listId;
    openModal('create-card-modal');
}

async function handleCreateCard(e) {
    e.preventDefault();
    const formData = new FormData(e.target);
    
    const data = {
        title: formData.get('title'),
        description: formData.get('description'),
        status: formData.get('status'),
        position: 0
    };
    
    try {
        showLoading();
        const response = await apiRequest(`/lists/${currentListForCard}/cards`, {
            method: 'POST',
            body: JSON.stringify(data)
        });
        
        if (response.ok) {
            closeModal('create-card-modal');
            e.target.reset();
            loadCards(currentListForCard);
            showToast('Cartão criado com sucesso!', 'success');
        } else {
            const error = await response.json();
            showToast(error.message || 'Erro ao criar cartão', 'error');
        }
    } catch (error) {
        showToast('Erro de conexão', 'error');
    } finally {
        hideLoading();
    }
}

// Utility functions
function openModal(modalId) {
    document.getElementById(modalId).classList.add('show');
}

function closeModal(modalId) {
    document.getElementById(modalId).classList.remove('show');
}

function showLoading() {
    loading.style.display = 'flex';
}

function hideLoading() {
    loading.style.display = 'none';
}

function showToast(message, type = 'info') {
    const toast = document.createElement('div');
    toast.className = `toast ${type}`;
    toast.textContent = message;
    
    document.getElementById('toast-container').appendChild(toast);
    
    setTimeout(() => {
        toast.remove();
    }, 5000);
}
