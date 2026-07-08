const writePostButton = document.querySelector('#writePostButton');
const postList = document.querySelector('#postList');

writePostButton.addEventListener('click', function () {
  location.href = '../writePost/index.html';
});

async function getPostsRequest() {
  return await apiClient.request(`/posts`,{
    errorMessage: '게시글 목록을 불러오지 못했습니다.'
  });
}

function createPostCard(post) {
  const postCard = document.createElement('article');
  postCard.className = 'post-card';

  postCard.addEventListener('click', function () {
    location.href = `../post/index.html?postId=${post.id}`;
  });

  postCard.innerHTML = `
    <div class="post-content">
      <h2>${post.title}</h2>

      <div class="post-info">
        <span>좋아요 ${post.likeCount || 0}</span>
        <span>댓글 ${post.commentCount || 0}</span>
        <span>조회수 0</span>
        <time>${formatDate(post.createTime)}</time>
      </div>
    </div>

    <div class="post-writer">
      <div class="writer-image"></div>
      <strong>${post.username}</strong>
    </div>
  `;

  return postCard;
}

function renderPosts(posts) {
  postList.innerHTML = '';

  if (posts.length === 0) {
    postList.innerHTML = '<p class="empty-message">등록된 게시글이 없습니다.</p>';
    return;
  }

  posts.forEach(function (post) {
    const postCard = createPostCard(post);
    postList.appendChild(postCard);
  });
}

async function loadPosts() {
  try {
    const posts = await getPostsRequest();

    //console.log(posts);

    renderPosts(posts);
  } catch (error) {
    console.error(error);
    postList.innerHTML = '<p class="empty-message">게시글을 불러오지 못했습니다.</p>';
  }
}

loadPosts();