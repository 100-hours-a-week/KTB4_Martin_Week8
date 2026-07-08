const passwordEditForm = document.querySelector('#passwordEditForm');
const passwordInput = document.querySelector('#password');
const passwordConfirmInput = document.querySelector('#passwordConfirm');
const passwordHelper = document.querySelector('#passwordHelper');
const passwordConfirmHelper = document.querySelector('#passwordConfirmHelper');

const loginUser = JSON.parse(localStorage.getItem('loginUser'));
const accessToken = localStorage.getItem('accessToken');

if (!loginUser || !accessToken) {
  alert('로그인이 필요합니다.');
  location.href = '../login/index.html';
}

function validatePassword(password, passwordConfirm) {
  passwordHelper.textContent = '';
  passwordConfirmHelper.textContent = '';

  if (password === '') {
    passwordHelper.textContent = '* 비밀번호를 입력해주세요.';
    return false;
  }

  if (passwordConfirm === '') {
    passwordConfirmHelper.textContent = '* 비밀번호를 한번 더 입력해주세요.';
    return false;
  }

  if (password !== passwordConfirm) {
    passwordConfirmHelper.textContent = '* 비밀번호가 일치하지 않습니다.';
    return false;
  }

  return true;
}

async function updatePasswordRequest(data) {
  return await apiClient.request(`/users/me/password`,{
    method: 'PATCH',
    body: data,
    errorMessage: '비밀번호 수정에 실패 하였습니다.'
    });
}

passwordEditForm.addEventListener('submit', async function (event) {
  event.preventDefault();

  const password = passwordInput.value;
  const passwordConfirm = passwordConfirmInput.value;

  if (!validatePassword(password, passwordConfirm)) {
    return;
  }

  try {
    await updatePasswordRequest({
      newPassword: password
    });

    alert('비밀번호가 수정되었습니다.');

    localStorage.clear();
    location.href = '../login/index.html';
  } catch (error) {
    console.error(error);
    alert(error.message);
  }
});