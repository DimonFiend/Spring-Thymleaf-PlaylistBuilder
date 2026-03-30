/*
 * Unified audio player controller. Handles loading, playback,
 * progress, volume, and playlist context for tracks on the page.
 */
document.addEventListener('DOMContentLoaded', () => {
    // Reference to the main audio player container
    const player = document.getElementById('audioPlayer');
    if (!player) return;

    // Core UI elements within the player
    const audio         = player.querySelector('audio');
    const titleEl       = player.querySelector('.playlist-title');
    const currentSongEl = player.querySelector('.current-song-title');
    const playPauseBtn  = player.querySelector('.play-pause-btn');
    const prevBtn       = player.querySelector('.prev-btn');
    const nextBtn       = player.querySelector('.next-btn');
    const progressRange = player.querySelector('.progress-range');
    const currentTimeEl = player.querySelector('.current-time');
    const volumeBtn     = player.querySelector('.volume-btn');
    const volumeIcon    = player.querySelector('.volume-icon');
    const volumeRange   = player.querySelector('.volume-range');

    //static playlist name from the container
    const trackListEl     = document.getElementById('track-list');
    const staticPlaylistName = trackListEl?.dataset.playlistName || '';

    // State: list of track URLs, current index, and last non-zero volume level
    let currentPlaylist = [], currentIndex = 0, lastVolume = 1;

    /**
     * Format seconds into M:SS string.
     */
    function formatTime(sec) {
        if (isNaN(sec)) return '0:00';
        const m = Math.floor(sec/60), s = Math.floor(sec%60);
        return `${m}:${s<10?'0'+s:s}`;
    }

    /**
     * Enable playback controls once track is loaded.
     */
    function enableControls() {
        playPauseBtn.disabled = false;
        prevBtn.disabled = nextBtn.disabled = progressRange.disabled = false;
    }

    /**
     * Derive display name from file URL (strip path and extension).
     */
    function extractName(url) {
        return url.split('/').pop().replace(/\.\w+$/, '');
    }


    /**
     * Load and play the track at the specified index.
     * Updates the audio src, UI, and highlights active list item.
     */
    async function loadAt(idx) {
        const url = currentPlaylist[idx];
        currentIndex = idx;
        audio.src = encodeURI(url);
        currentSongEl.textContent = extractName(url);
        audio.load();
        await audio.play();
        playPauseBtn.querySelector('i').className = 'bi bi-pause-fill';
        enableControls();
        document.querySelectorAll('.track-item').forEach(el =>
            el.classList.toggle('active', Number(el.dataset.index) === idx)
        );
    }

    /**
     * Start a new playlist: set header and play first (or specified) track.
     */
    async function loadPlaylist(tracks, name, start = 0) {
        const titleEl       = player.querySelector('.playlist-title');
        const currentSongEl = player.querySelector('.current-song-title');
        titleEl.textContent       = name;

        if (!tracks || tracks.length === 0) {
            audio.pause();
            audio.src = '';
            audio.currentTime = 0;

            // clear UI
            currentSongEl.textContent = '';
            progressRange.value = 0;
            currentTimeEl.textContent = '0:00';

            // disable controls
            playPauseBtn.disabled  = true;
            prevBtn.disabled       = true;
            nextBtn.disabled       = true;
            progressRange.disabled = true;
            return;
        }

        currentPlaylist = tracks;
        await loadAt(start);
    }

    // Playback control handlers:

    async function togglePlay() {
        if (audio.paused) {
            await audio.play();
            playPauseBtn.querySelector('i').className = 'bi bi-pause-fill';
        } else {
            audio.pause();
            playPauseBtn.querySelector('i').className = 'bi bi-play-fill';
        }
    }

    async function playNext() {
        if (currentIndex < currentPlaylist.length - 1) {
            await loadAt(currentIndex + 1);
        } else {
            audio.pause();
            playPauseBtn.querySelector('i').className = 'bi bi-play-fill';
        }
    }

    async function playPrev() {
        if (currentIndex > 0) {
            await loadAt(currentIndex - 1);
        } else {
            audio.currentTime = 0;
        }
    }

    /**
     * Update the progress slider and time display as track plays.
     */
    function updateProgress() {
        if (!audio.duration) return;
        const pct = audio.currentTime / audio.duration * 100;
        progressRange.value = pct;
        currentTimeEl.textContent = formatTime(audio.currentTime);
    }
    /**
     * Seek to position when user drags progress slider.
     */
    function seek() {
        if (!audio.duration) return;
        audio.currentTime = progressRange.value / 100 * audio.duration;
    }

    /**
     * Adjust audio volume and update icon.
     */
    function setVolume() {
        const v = Number(volumeRange.value);
        audio.volume = v;
        if (v > 0) lastVolume = v;
        volumeIcon.className =
            v === 0   ? 'bi bi-volume-mute'
                : v < 0.5  ? 'bi bi-volume-down'
                    :            'bi bi-volume-up';
    }
    /**
     * Toggle mute/unmute and restore previous volume level.
     */
    function toggleMute() {
        if (audio.volume > 0) {
            lastVolume = audio.volume;
            audio.volume = 0;
            volumeRange.value = 0;
        } else {
            audio.volume = lastVolume;
            volumeRange.value = lastVolume;
        }
        setVolume();
    }

    // Wire up event listeners
    playPauseBtn .addEventListener('click', togglePlay);
    prevBtn      .addEventListener('click', playPrev);
    nextBtn      .addEventListener('click', playNext);
    audio        .addEventListener('timeupdate', updateProgress);
    audio        .addEventListener('ended', playNext);
    progressRange.addEventListener('input', seek);
    volumeRange  .addEventListener('input', setVolume);
    volumeBtn    .addEventListener('click', toggleMute);

    /**
     * Bind "Play All" buttons to load the full playlist JSON data.
     */
    document.querySelectorAll('.play-playlist-btn, .play-all-btn').forEach(btn => {
        btn.addEventListener('click', () => {
            const name   = btn.dataset.playlistName || '';
            const tracks = JSON.parse(btn.dataset.tracks || '[]');
            loadPlaylist(tracks, name, 0);
        });
    });

    /**
     * Bind individual track play buttons; reuses staticPlaylistName when
     * playing within a playlist context.
     */
    document.querySelectorAll('.play-track-btn').forEach(btn => {
        btn.addEventListener('click', () => {
            if (btn.dataset.url) {
                // shop / standalone audio → clear header
                loadPlaylist([ btn.dataset.url ], '', 0);
            } else {
                // in-playlist review → reuse staticPlaylistName
                const name   = btn.dataset.playlistName || '';
                const item = btn.closest('.track-item');
                const idx  = Number(item.dataset.index);
                const tracks = Array.from(document.querySelectorAll('.track-item'))
                    .map(el => el.dataset.url);
                loadPlaylist(tracks, staticPlaylistName, idx);
            }
        });
    });
});
