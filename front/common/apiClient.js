const API_BASE_URL = 'http://localhost:8080';

function getUserId() {
  return localStorage.getItem('userId');
}

function getLoginUser() {
  return JSON.parse(localStorage.getItem('loginUser'));
}

function createUrl(path, withUserId) {
  const url = new URL(path, API_BASE_URL);

  if (withUserId) {
    const userId = getUserId();

    if (!userId) {
      throw new Error('로그인이 필요합니다.');
    }

    url.searchParams.set('userId', userId);
  }

  return url.toString();
}

async function request(path, options = {}) {
  const method = options.method || 'GET';
  const body = options.body;
  const withUserId = options.withUserId || false;
  const errorMessage = options.errorMessage || '요청에 실패하였습니다.';
  const accessToken = localStorage.getItem('accessToken');

  const fetchOptions = {
    method: method,
    headers: {},
    credentials: 'include'
  };
  

  if (body !== undefined) {
    fetchOptions.headers['Content-Type'] = 'application/json';
    fetchOptions.body = JSON.stringify(body);
  }

  if (accessToken) {
    fetchOptions.headers['Authorization'] = `Bearer ${accessToken}`;
  }

  const response = await fetch(createUrl(path, withUserId), fetchOptions);
  const result = await response.json();

  if (!response.ok) {
    throw new Error(result.message || result.detail || errorMessage);
  }

  return result.data;
}

function formatDate(dateText) {
  if (!dateText) {
    return '';
  }

  return dateText.replace('T', ' ').slice(0, 19);
}

window.apiClient = {
  request,
  getUserId,
  getLoginUser,
  formatDate
};