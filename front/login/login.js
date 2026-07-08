const signupLink = document.querySelector('#signupLink');
const loginForm = document.querySelector('#loginForm');
const emailInput = document.querySelector('#email');
const passwordInput = document.querySelector('#password');
const loginButton = document.querySelector('#loginButton');
const message = document.querySelector('#message');

function checkLoginInput() {
  const email = emailInput.value;
  const password = passwordInput.value;

  const isEmailValid = emailInput.validity.valid;
  const isPasswordValid = password !== '';

  if (email !== '' && isEmailValid && isPasswordValid) {
    loginButton.classList.add('is-active');
  } else {
    loginButton.classList.remove('is-active');
  }
}

emailInput.addEventListener('input', checkLoginInput);
passwordInput.addEventListener('input', checkLoginInput);

async function loginRequest(data){
    return await apiClient.request(`/users/login`,{
        method: 'POST',
        body: data,
        errorMessage: '로그인에 실패하였습니다.'
    });
}

loginForm.addEventListener('submit', async function (event) {
  event.preventDefault();

  const email = emailInput.value;
  const password = passwordInput.value;

  if (email === '' || password === '') {
    message.textContent = '이메일과 비밀번호를 모두 입력해주세요.'
    return;
  }

  const loginData = {
    email: email,
    password: password
  };

  try {
    const result = await loginRequest(loginData);

    //console.log(result);

    localStorage.setItem('loginUser', JSON.stringify(result.user));
    localStorage.setItem('userId', result.user.id);
    localStorage.setItem('accessToken', result.token.accessToken);

    alert('로그인에 성공했습니다.');

    location.href = '../posts/index.html';
  } catch (error) {
    console.error(error);

    message.textContent = error.message;
    message.style.color = 'red';
  }
});

signupLink.addEventListener('click', function (event) {
  event.preventDefault();

  location.href = '../signup/index.html';
});