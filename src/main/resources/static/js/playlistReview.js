document.addEventListener('DOMContentLoaded', () => {
    const header     = document.getElementById('playlistHeader');
    const id         = header.dataset.playlistId;
    const likeBtn    = document.getElementById('likeBtn');
    const unlikeBtn  = document.getElementById('unlikeBtn');
    const likeCount  = document.getElementById('likeCount');
    const csrfToken  = document.querySelector('meta[name="_csrf"]').content;
    const csrfHeader = document.querySelector('meta[name="_csrf_header"]').content;

    /**
     * Helper to perform a POST request to toggle like state,
     * then invoke callback with parsed JSON response.
     * @param {string} url - endpoint to call
     * @param {Function} cb - callback to handle JSON data
     */
    function ajaxToggle(url, cb) {
        fetch(url, {
            method: 'POST',
            headers: {
                [csrfHeader]: csrfToken,
                'Accept':     'application/json'
            }
        })
            .then(r => r.json())
            .then(cb)
            .catch(e => console.error('Like toggle failed', e));
    }

    // When "Like" is clicked
    likeBtn.addEventListener('click', () => {
        ajaxToggle(`/Community/api/like/${id}`, data => {
            likeCount.textContent = data.likes;
            likeBtn.classList.add('d-none');
            unlikeBtn.classList.remove('d-none');
        });
    });

    // When "Unlike" is clicked
    unlikeBtn.addEventListener('click', () => {
        ajaxToggle(`/Community/api/unlike/${id}`, data => {
            likeCount.textContent = data.likes;
            unlikeBtn.classList.add('d-none');
            likeBtn.classList.remove('d-none');
        });
    });
});
