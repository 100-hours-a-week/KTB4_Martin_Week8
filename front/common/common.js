function isLoggedIn() {
  return localStorage.getItem('loginUser') && localStorage.getItem('userId');
}

function createCommonHeader() {
  if (document.querySelector('.site-header')) {
    return;
  }

  const showProfile = document.body.dataset.headerProfile === 'true';
  const showBack = document.body.dataset.headerBack === 'true';

  const header = document.createElement('header');
  header.className = 'site-header';

  if (showBack) {
    const backButton = document.createElement('button');
    backButton.type = 'button';
    backButton.className = 'header-back-button';
    backButton.textContent = '<';

    backButton.addEventListener('click', function () {
      history.back();
    });

    header.appendChild(backButton);
  }

  const titleButton = document.createElement('button');
  titleButton.type = 'button';
  titleButton.className = 'site-title-button';
  titleButton.textContent = '아무 말 대잔치';

  titleButton.addEventListener('click', function () {
    if (isLoggedIn()) {
      location.href = '../posts/index.html';
    }
  });

  header.appendChild(titleButton);

  if (showProfile) {
    const profileButton = document.createElement('button');
    profileButton.type = 'button';
    profileButton.className = 'profile-button';
    profileButton.id = 'profileButton';

    const profileImage = document.createElement('span');
    profileImage.className = 'profile-image';

    profileButton.appendChild(profileImage);
    header.appendChild(profileButton);

    createProfileMenu(header, profileButton);
  }

  document.body.prepend(header);
}

function createProfileMenu(header, profileButton) {
  const profileMenu = document.createElement('div');
  profileMenu.className = 'profile-menu';

  profileMenu.innerHTML = `
    <button type="button" id="userEditMenu">회원정보수정</button>
    <button type="button" id="passwordEditMenu">비밀번호수정</button>
    <button type="button" id="logoutMenu">로그아웃</button>
  `;

  header.appendChild(profileMenu);

  const userEditMenu = profileMenu.querySelector('#userEditMenu');
  const passwordEditMenu = profileMenu.querySelector('#passwordEditMenu');
  const logoutMenu = profileMenu.querySelector('#logoutMenu');

  profileButton.addEventListener('click', function () {
    profileMenu.classList.toggle('is-open');
  });

  userEditMenu.addEventListener('click', function () {
    location.href = '../userEdit/index.html';
  });

  passwordEditMenu.addEventListener('click', function () {
    location.href = '../passwordEdit/index.html';
  });

  logoutMenu.addEventListener('click', function () {
    localStorage.clear();
    location.href = '../login/index.html';
  });
}

createCommonHeader();