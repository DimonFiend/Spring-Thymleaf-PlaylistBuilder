/**
 * Displays a Bootstrap toast notification.
 *
 * @param {string} message - The body text of the toast.
 * @param {Object} [options={}] - Optional settings for the toast.
 * @param {string} [options.title='Notification'] - Header title text.
 * @param {boolean} [options.autohide=true] - Whether toast hides automatically.
 * @param {number} [options.delay=3000] - Delay in ms before auto-hiding.
 * @param {string} [options.bgClass=''] - Additional background CSS class (e.g. 'bg-success').
 */
export function showToast(message, options = {}) {
    const {
        title = 'Notification',
        autohide = true,
        delay = 3000,
        bgClass = ''
    } = options;


    let container = document.getElementById('toast-container');
    if (!container) {
        container = document.createElement('div');
        container.id = 'toast-container';
        container.className = 'position-fixed bottom-0 end-0 p-3';
        container.style.zIndex = '1100';
        document.body.appendChild(container);
    }

    const toastEl = document.createElement('div');
    toastEl.className = `toast ${bgClass}`;
    toastEl.setAttribute('role', 'alert');
    toastEl.setAttribute('aria-live', 'assertive');
    toastEl.setAttribute('aria-atomic', 'true');
    toastEl.setAttribute('data-bs-autohide', autohide);
    toastEl.setAttribute('data-bs-delay', delay);

    toastEl.innerHTML = `
    <div class="toast-header ${bgClass}">
      <strong class="me-auto text-light">${title}</strong>
      <button type="button" class="btn-close btn-close-white" data-bs-dismiss="toast" aria-label="Close"></button>
    </div>
    <div class="toast-body">${message}</div>
  `;

    container.appendChild(toastEl);

    const bsToast = new bootstrap.Toast(toastEl);
    bsToast.show();

    toastEl.addEventListener('hidden.bs.toast', () => {
        toastEl.remove();

        if (container.querySelectorAll('.toast').length === 0) {
            container.remove();
        }
    });
}
