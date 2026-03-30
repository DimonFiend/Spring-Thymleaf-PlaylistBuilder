import { fetchPlaylists, toggleSong, createPlaylist } from './modules/api.js';
import { renderPlaylists, showError }                 from './modules/ui.js';

/**
 * Manages the “Add to Playlist” modal:
 *  - Fetches user’s playlists
 *  - Allows filtering and toggling the presence of the current song
 *  - Supports creating new playlists on the fly
 */
document.addEventListener('DOMContentLoaded', () => {
    let songId, playlists = [];

    // Modal and form controls
    const filterInput       = document.getElementById('playlistFilter');
    const createBtn         = document.getElementById('createPlaylistBtn');
    const newNameInput      = document.getElementById('newPlaylistName');
    const newPublicCheckbox = document.getElementById('newPlaylistPublic');
    const modalEl           = document.getElementById('playlistModal');
    const spinnerEl         = document.getElementById('modalSpinner');
    const contentEl         = document.getElementById('playlistContent');
    const bsModal           = new bootstrap.Modal(modalEl);

    /**
     * Show the modal and load the user’s playlists from the server.
     * Displays a spinner while loading, then renders the list.
     */
    async function loadAndShow() {
        // Show spinner, hide content
        spinnerEl.classList.remove('d-none');
        contentEl.classList.add('d-none');
        bsModal.show();

        try {
            playlists = await fetchPlaylists(songId);
            render();
            // hide spinner, show content
            spinnerEl.classList.add('d-none');
            contentEl.classList.remove('d-none');
        } catch (err) {
            bsModal.hide();
            showError(err.message);
        }
    }

    /**
     * Render the playlists into the modal’s list,
     * applying the current text filter and wiring up add/remove callbacks.
     */
    function render() {
        renderPlaylists(
            playlists,
            filterInput.value.trim(),
            async (plId, alreadyIn) => {
                try {
                    await toggleSong(plId, songId, alreadyIn);
                    playlists = playlists.map(pl =>
                        pl.id === plId ? { ...pl, containsSong: !alreadyIn } : pl
                    );
                    render();
                } catch (e) {
                    showError(e.message);
                }
            }
        );
    }

    /**
     * Create a new playlist via API, then add it to our local list.
     * Clears the form input on success.
     */
    createBtn.addEventListener('click', async () => {
        try {
            const name     = newNameInput.value.trim();
            const isPublic = newPublicCheckbox.checked;
            const json     = await createPlaylist(name, isPublic);
            playlists.push({ ...json, containsSong: false });
            newNameInput.value = '';
            render();
        } catch (e) {
            showError(e.message);
        }
    });

    // Re-render whenever the user types in the filter box
    filterInput.addEventListener('input', render);

    // Wire up every “+ Add to Playlist” button on the page
    document.querySelectorAll('.add-to-playlist-btn').forEach(btn => {
        btn.addEventListener('click', () => {
            songId = btn.getAttribute('data-song-id');
            loadAndShow();
        });
    });
});
