const csrfToken  = document.querySelector('meta[name="_csrf"]').content;
const csrfHeader = document.querySelector('meta[name="_csrf_header"]').content;

/**
 * Fetch playlists for a given songId
 * @param {string} songId
 * @returns {Promise<Array>}
 */
export async function fetchPlaylists(songId) {
    const res = await fetch(`/api/playlists?songId=${songId}`, {
        credentials: 'same-origin',
        headers: { [csrfHeader]: csrfToken }
    });
    if (!res.ok) throw new Error(`HTTP ${res.status}`);
    return res.json();
}

/**
 * Toggle adding/removing song from a playlist
 * @param {*} playlistId
 * @param {*} songId
 * @param {*} alreadyIn
 */
export async function toggleSong(playlistId, songId, alreadyIn) {
    const method = alreadyIn ? 'DELETE' : 'POST';
       // Use the DELETE URL when removing, but the POST URL (no songId in path) when adding:
           const url = alreadyIn ?
               `/api/playlists/${playlistId}/songs/${songId}` : `/api/playlists/${playlistId}/songs`;
       const opts = {
                 method,
             credentials: 'same-origin',
             headers: {
               [csrfHeader]: csrfToken,
                   'Content-Type': 'application/json'
             },
         ...(alreadyIn ? {} : { body: JSON.stringify({ songId }) })
       };
       const res = await fetch(url, opts);
    if (!res.ok) throw new Error(`HTTP ${res.status}`);
}

/**
 * Create a new playlist
 * @param {string} name
 * @param {boolean} isPublic
 * @returns {Promise<Object>} { id, name, isPublic }
 */
export async function createPlaylist(name, isPublic) {
    const res  = await fetch('/api/playlists/createPlaylist', {
        method: 'POST',
        credentials: 'same-origin',
        headers: {
            [csrfHeader]: csrfToken,
            'Content-Type':'application/json'
        },
        body: JSON.stringify({ name, isPublic })
    });
    const json = await res.json();
    if (!res.ok) throw new Error(json.error || res.statusText);
    return json;
}

/**
 * Delete a playlist by ID.
 * @param {number} playlistId
 */
export async function deletePlaylist(playlistId) {
    const res = await fetch(`/api/playlists/${playlistId}`, {
        method: 'DELETE',
        credentials: 'same-origin',
        headers: { [csrfHeader]: csrfToken }
    });
    if (!res.ok) {
        const text = await res.text();
        throw new Error(text || `HTTP ${res.status}`);
    }
}
