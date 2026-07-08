const userEditForm = document.querySelector('#userEditForm');
const emailText = document.querySelector('#emailText');
const nicknameInput = document.querySelector('#nickname');
const nicknameHelper = document.querySelector('#nicknameHelper');
const deleteUserButton = document.querySelector('#deleteUserButton');
const toastMessage = document.querySelector('#toastMessage');

const loginUser = JSON.parse(localStorage.getItem('loginUser'));
const accessToken = localStorage.getItem('accessToken');

if (!loginUser || !accessToken) {
  alert('로그인이 필요합니다.');
  location.href = '../login/index.html';
}

emailText.textContent = loginUser.email;
nicknameInput.value = loginUser.username;

function showToast(message) {
  toastMessage.textContent = message;
  toastMessage.classList.remove('is-hidden');

  setTimeout(function () {
    toastMessage.classList.add('is-hidden');
  }, 1500);
}

function validateNickname(username) {
  if (username === '') {
    nicknameHelper.textContent = '* 닉네임을 입력해주세요.';
    nicknameHelper.style.color = '#ff3b30';
    return false;
  }

  if (username.length > 10) {
    nicknameHelper.textContent = '* 닉네임은 최대 10자 까지 작성 가능합니다.';
    nicknameHelper.style.color = '#ff3b30';
    return false;
  }

  nicknameHelper.textContent = '';
  return true;
}

async function updateUserRequest(data) {
  return await apiClient.request('/users/me', {
    method: 'PATCH',
    body: data,
    errorMessage: '회원 정보 수정에 실패하였습니다.'
  });
}

async function deleteUserRequest() {
  return await apiClient.request('/users/me', {
    method: 'DELETE',
    errorMessage: '회원 탈퇴에 실패했습니다.'
  });
}

userEditForm.addEventListener('submit', async function (event) {
  event.preventDefault();

  const username = nicknameInput.value.trim();

  if (!validateNickname(username)) {
    return;
  }

  try {
    const result = await updateUserRequest({ username });

    localStorage.setItem('loginUser', JSON.stringify(result));
    localStorage.setItem('userId', result.id);

    nicknameInput.value = result.username;
    showToast('수정완료');
  } catch (error) {
    console.error(error);

    nicknameHelper.textContent = `* ${error.message}`;
    nicknameHelper.style.color = '#ff3b30';
  }
});

deleteUserButton.addEventListener('click', async function () {
  const confirmed = confirm('회원 탈퇴를 진행하시겠습니까?');

  if (!confirmed) {
    return;
  }

  try {
    await deleteUserRequest();

    localStorage.clear();
    location.href = '../login/index.html';
  } catch (error) {
    console.error(error);
    alert(error.message);
  }
});