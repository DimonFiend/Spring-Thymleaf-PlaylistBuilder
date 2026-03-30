/**
 * Renders the playlist list into the UL.
 * @param {Array} playlists
 * @param {string} filterTerm
 * @param {function} onToggle(playlistId, alreadyIn)
 */
export function renderPlaylists(playlists, filterTerm, onToggle) {
    const ul = document.getElementById('existingPlaylists');
    ul.innerHTML = '';

    playlists
        .filter(pl => pl.name.toLowerCase().includes(filterTerm.toLowerCase()))
        .forEach(pl => {
            const li = document.createElement('li');
            li.className = 'list-group-item d-flex justify-content-between align-items-center';
            li.textContent = `${pl.name}${pl.isPublic ? ' (public)' : ''}`;

            const btn = document.createElement('button');
            btn.type        = 'button';
            btn.className   = pl.containsSong
                ? 'btn btn-sm btn-danger'
                : 'btn btn-sm btn-success';
            btn.textContent = pl.containsSong ? 'Remove' : 'Add';
            btn.onclick     = () => onToggle(pl.id, pl.containsSong);

            li.appendChild(btn);
            ul.appendChild(li);
        });
}

/** Show a modal with an error message */
export function showError(msg) {
    document.getElementById('apiErrorMessage').textContent = msg;
    new bootstrap.Modal(document.getElementById('apiErrorModal')).show();
}
