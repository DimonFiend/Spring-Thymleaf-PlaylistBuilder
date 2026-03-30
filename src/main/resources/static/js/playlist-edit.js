document.addEventListener('DOMContentLoaded', () => {
    // Obtain the <ul> or <ol> container for track items
    const list = document.getElementById('track-list');
    if (!list) return;

    // Delegate click events to the list for move/remove buttons
    list.addEventListener('click', e => {
        const btn = e.target.closest('button');
        if (!btn || !list.contains(btn)) return;

        // Identify the <li> containing this button
        const li = btn.closest('li');
        if (!li) return;

        if (btn.classList.contains('move-up')) {
            const prev = li.previousElementSibling;
            if (prev) prev.before(li);
        }
        else if (btn.classList.contains('move-down')) {
            const next = li.nextElementSibling;
            if (next) next.after(li);
        }
        else if (btn.classList.contains('remove')) {
            li.remove();
        }
        else {
            return;
        }

        // After reordering or removal, re-sync hidden track ID inputs
        Array.from(list.querySelectorAll('input[name="trackIds"]'))
            .forEach(input => input.name = 'trackIds');
    });

    // Enable drag-and-drop sorting if Sortable.js is loaded
    if (window.Sortable) {
        Sortable.create(list, {
            animation: 150,
            ghostClass: 'sortable-ghost',
            onEnd: () => {
                Array.from(list.querySelectorAll('input[name="trackIds"]'))
                    .forEach(input => input.name = 'trackIds');
            }
        });
    }
});
