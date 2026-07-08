const signupForm = document.querySelector('#signupForm');
const emailInput = document.querySelector('#email');
const passwordInput = document.querySelector('#password');
const passwordCheckInput = document.querySelector('#passwordCheck');
const nicknameInput = document.querySelector('#nickname');
const loginButton = document.querySelector('#loginButton');

async function signupRequest(data) {
  return await apiClient.request(`/users/signup`,{
    method: 'POST',
    body: data,
    errorMessage: '회원가입에 실패 했습니다.'
  });
}

signupForm.addEventListener('submit', async function (event) {
  event.preventDefault();

  const email = emailInput.value;
  const password = passwordInput.value;
  const passwordCheck = passwordCheckInput.value;
  const username = nicknameInput.value.trim();

  if (email === '' || password === '' || passwordCheck === '' || username === '') {
    alert('모든 항목을 입력해주세요.');
    return;
  }

  if (password !== passwordCheck) {
    alert('비밀번호가 일치하지 않습니다.');
    return;
  }

  const signupData = {
    username: username,
    email: email,
    password: password
  };

  try {
    const result = await signupRequest(signupData);
    alert('회원가입에 성공하였습니다.');
    location.href = '../login/index.html';
  } catch (error) {
    console.error(error);
    alert(error.message);
  }
});

loginButton.addEventListener('click', function () {
  location.href = '../login/index.html';
});
