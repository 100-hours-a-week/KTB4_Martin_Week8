const postTitle = document.querySelector('#postTitle');
const postWriter = document.querySelector('#postWriter');
const postCreatedAt = document.querySelector('#postCreatedAt');
const postImage = document.querySelector('#postImage');
const postContent = document.querySelector('#postContent');
const likeCount = document.querySelector('#likeCount');
const viewCount = document.querySelector('#viewCount');
const commentCount = document.querySelector('#commentCount');

const editPostButton = document.querySelector('#editPostButton');
const deletePostButton = document.querySelector('#deletePostButton');
const postActions = document.querySelector('.post-actions');

const commentInput = document.querySelector('#commentInput');
const commentSubmitButton = document.querySelector('#commentSubmitButton');
const commentList = document.querySelector('#commentList');

const deleteModal = document.querySelector('#deleteModal');
const deleteModalTitle = document.querySelector('#deleteModalTitle');
const cancelDeleteButton = document.querySelector('#cancelDeleteButton');
const confirmDeleteButton = document.querySelector('#confirmDeleteButton');

const postId = new URLSearchParams(location.search).get('postId');
const userId = apiClient.getUserId();
const likeButton = document.querySelector('#likeButton');

let liked = false;
let deleteTarget = null;
let deleteCommentId = null;
let editingCommentId = null;

async function getPostRequest() {
  return await apiClient.request(`/posts/${postId}`, {
    withUserId: true,
    errorMessage: '게시글을 불러오지 못했습니다.'
  });
}

async function getCommentsRequest() {
  return await apiClient.request(`/posts/${postId}/comments`,{
    errorMessage: '댓글을 불러오지 못했습니다.'
  });
}

async function addCommentRequest(data) {
  return await apiClient.request(`/posts/${postId}/comments`, {
    method: 'POST',
    withUserId: true,
    body: data,
    errorMessage: '댓글을 작성하지 못했습니다.'
  });
}

async function updateCommentRequest(commentId, data) {
  return await apiClient.request(`/posts/${postId}/comments/${commentId}`, {
    withUserId: true,
    method: 'PUT',
    body: data,
    errorMessage: '댓글을 수정하지 못했습니다.'
  });
}

async function deletePostRequest() {
  return await apiClient.request(`/posts/${postId}`, {
    withUserId: true,
    method: 'DELETE',
    errorMessage: '게시글을 삭제하지 못했습니다.'
  });
}

async function deleteCommentRequest(commentId) {
  return await apiClient.request(`/posts/${postId}/comments/${commentId}`, {
    withUserId: true,
    method: 'DELETE',
    errorMessage: '댓글을 삭제하지 못했습니다.'
  });
}

async function likePostRequest() {
  return await apiClient.request(`/posts/${postId}/like`, {
    withUserId: true,
    method: 'POST'
  });
}

async function unlikePostRequest() {
  return await apiClient.request(`/posts/${postId}/unlike`, {
    withUserId: true,
    method: 'POST'
  });
}

function renderPost(post) {
  postTitle.textContent = post.title;
  postWriter.textContent = post.username;
  postCreatedAt.textContent = apiClient.formatDate(post.createTime);
  postContent.textContent = post.content;
  likeCount.textContent = post.likeCount || 0;
    liked = post.liked || false;

    if (liked) {
    likeButton.classList.add('is-liked');
    } else {
    likeButton.classList.remove('is-liked');
    }
  commentCount.textContent = post.commentCount || 0;
  viewCount.textContent = 0; //나중에 post.viewCount로 수정하기 

  if (post.attaches && post.attaches.length > 0) {
    postImage.style.backgroundImage = `url(${post.attaches[0].attachUrl})`;
    postImage.style.backgroundSize = 'cover';
    postImage.style.backgroundPosition = 'center';
  }

  if (String(post.userId) === String(userId)) {
    postActions.style.display = 'flex';
  } else {
    postActions.style.display = 'none';
  }
}

function startEditComment(comment) {
  editingCommentId = comment.id;
  commentInput.value = comment.content;
  commentSubmitButton.textContent = '댓글 수정';
  commentInput.focus();
}

function resetCommentForm() {
  editingCommentId = null;
  commentInput.value = '';
  commentSubmitButton.textContent = '댓글 등록';
}

function createCommentItem(comment) {
  const commentItem = document.createElement('article');
  commentItem.className = 'comment-item';

  const commentHeader = document.createElement('div');
  commentHeader.className = 'comment-header';

  const writerImage = document.createElement('span');
  writerImage.className = 'writer-image';

  const writerName = document.createElement('strong');
  writerName.textContent = comment.username;

  const createdAt = document.createElement('time');
  createdAt.textContent = formatDate(comment.createTime);

  commentHeader.appendChild(writerImage);
  commentHeader.appendChild(writerName);
  commentHeader.appendChild(createdAt);

  if (String(comment.userId) === String(userId)) {
    const commentActions = document.createElement('div');
    commentActions.className = 'comment-actions';

    const editButton = document.createElement('button');
    editButton.type = 'button';
    editButton.textContent = '수정';

    editButton.addEventListener('click', function () {
      startEditComment(comment);
    });

    const deleteButton = document.createElement('button');
    deleteButton.type = 'button';
    deleteButton.textContent = '삭제';

    deleteButton.addEventListener('click', function () {
      openDeleteModal('comment', comment.id);
    });

    commentActions.appendChild(editButton);
    commentActions.appendChild(deleteButton);
    commentHeader.appendChild(commentActions);
  }

  const content = document.createElement('p');
  content.textContent = comment.content;

  commentItem.appendChild(commentHeader);
  commentItem.appendChild(content);

  return commentItem;
}
function renderLike(likeData) {
  liked = likeData.liked;
  likeCount.textContent = likeData.likeCount;

  if (liked) {
    likeButton.classList.add('is-liked');
  } else {
    likeButton.classList.remove('is-liked');
  }
}

function renderComments(comments) {
  commentList.innerHTML = '';

  comments.forEach(function (comment) {
    const commentItem = createCommentItem(comment);
    commentList.appendChild(commentItem);
  });
}

function openDeleteModal(type, commentId) {
  deleteTarget = type;
  deleteCommentId = commentId;

  if (type === 'post') {
    deleteModalTitle.textContent = '게시글을 삭제하시겠습니까?';
  }

  if (type === 'comment') {
    deleteModalTitle.textContent = '댓글을 삭제하시겠습니까?';
  }

  deleteModal.classList.remove('is-hidden');
}

function closeDeleteModal() {
  deleteTarget = null;
  deleteCommentId = null;
  deleteModal.classList.add('is-hidden');
}

async function loadPost() {
  try {
    const post = await getPostRequest();
    renderPost(post);
  } catch (error) {
    console.error(error);
    alert(error.message);
    location.href = '../posts/index.html';
  }
}

async function loadComments() {
  try {
    const comments = await getCommentsRequest();
    renderComments(comments);
  } catch (error) {
    console.error(error);
    alert(error.message);
  }
}

editPostButton.addEventListener('click', function () {
  location.href = `../writePost/index.html?postId=${postId}`;
});

deletePostButton.addEventListener('click', function () {
  openDeleteModal('post');
});

cancelDeleteButton.addEventListener('click', function () {
  closeDeleteModal();
});

confirmDeleteButton.addEventListener('click', async function () {
  try {
    if (deleteTarget === 'post') {
      await deletePostRequest();
      alert('게시글이 삭제되었습니다.');
      location.href = '../posts/index.html';
      return;
    }

    if (deleteTarget === 'comment') {
      await deleteCommentRequest(deleteCommentId);
      closeDeleteModal();
      resetCommentForm();
      await loadPost();
      await loadComments();
    }
  } catch (error) {
    console.error(error);
    alert(error.message);
  }
});

function renderLike(likeData) {
  liked = likeData.liked;
  likeCount.textContent = likeData.likeCount;

  if (liked) {
    likeButton.classList.add('is-liked');
  } else {
    likeButton.classList.remove('is-liked');
  }
}

likeButton.addEventListener('click', async function () {
  if (!userId) {
    alert('로그인이 필요합니다.');
    location.href = '../login/index.html';
    return;
  }

  try {
    let likeData;

    if (liked) {
      likeData = await unlikePostRequest();
    } else {
      likeData = await likePostRequest();
    }

    renderLike(likeData);


  } catch (error) {
    console.error(error);
    alert(error.message);
  } 

});

commentSubmitButton.addEventListener('click', async function () {
  const content = commentInput.value.trim();

  if (!userId) {
    alert('로그인이 필요합니다.');
    location.href = '../login/index.html';
    return;
  }

  if (content === '') {
    alert('댓글을 입력해주세요.');
    return;
  }

  try {
    if (editingCommentId) {
      await updateCommentRequest(editingCommentId, {
        content: content
      });

      resetCommentForm();
      await loadComments();
      return;
    }

    await addCommentRequest({
        content: content
    });

    resetCommentForm();
    await loadPost();
    await loadComments();
  } catch (error) {
    console.error(error);
    alert(error.message);
  }
});

if (!postId) {
  alert('게시글 정보가 없습니다.');
  location.href = '../posts/index.html';
} else {
  loadPost();
  loadComments();
}