const postForm = document.querySelector('#postForm');
const titleInput = document.querySelector('#title');
const contentInput = document.querySelector('#content');
const attachFileInput = document.querySelector('#attachFile');
const pageTitle = document.querySelector('#pageTitle');
const submitButton = document.querySelector('#submitButton');
const postId = new URLSearchParams(location.search).get('postId');
const isEditMode = postId !== null;
const userId = apiClient.getUserId();

async function getPostRequest(postId){
  return await apiClient.request(`/posts/${postId}`,{
    withUserId: true,
    errorMessage: '게시글을 가져오지 못했습니다.'
  });
}

async function createPostRequest(userId, data) {
  return await apiClient.request(`/posts`,{
    withUserId: true,
    method: 'POST',
    body: data,
    errorMessage: '게시글 작성에 실패했습니다.'
  });
}

async function updatePostRequest(postId, userId, data) {
  return await apiClient.request(`/posts/${postId}`,{
    withUserId: true,
    method: 'PATCH',
    body: data,
    errorMessage: '게시글 수정에 실패했습니다.'
  });
}

async function createAttachRequest(postId, userId, data) {
  return await apiClient.request(`/posts/${postId}/attachments`, {
    withUserId: true,
    Method: 'POST',
    body: data,
    errorMessage: '첨부파일 등록에 실패하였습니다.'
  });
}

async function initEditMode() {
  if (!isEditMode) {
    return;
  }

  pageTitle.textContent = '게시글 수정';
  submitButton.textContent = '수정하기';

  try {
    const post = await getPostRequest(postId);

    titleInput.value = post.title;
    contentInput.value = post.content;
  } catch (error) {
    console.error(error);
    alert(error.message);
    location.href = '../posts/index.html';
  }
}

postForm.addEventListener('submit', async function (event) {
  event.preventDefault();

  const title = titleInput.value.trim();
  const content = contentInput.value.trim();

  if (!userId) {
    alert('로그인이 필요합니다.');
    location.href = '../login/index.html';
    return;
  }

  if (title === '' || content === '') {
    alert('제목과 내용을 모두 입력해주세요.');
    return;
  }

  const postData = {
    title: title,
    content: content
  };

  try {
    if (isEditMode) {
      await updatePostRequest(postId, userId, postData);

      alert('게시글이 수정되었습니다.');
      location.href = `../post/index.html?postId=${postId}`;
      return;
    }
    const postResult = await createPostRequest(userId, postData);
    const createdPostId = postResult.id;

    if (attachFileInput.files.length > 0) {
      const file = attachFileInput.files[0];

      const attachData = {
        attachUrl: file.name
      };

      await createAttachRequest(createdPostId, userId, attachData);
    }

    alert('게시글이 작성되었습니다.');
    location.href = '../posts/index.html';
  } catch (error) {
    console.error(error);
    alert(error.message);
  }
});

initEditMode();