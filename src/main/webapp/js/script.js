// UI/UX Logic

// Sidebar Toggle Logic
function toggleSidebar() {
    const sidebar = document.getElementById('sidebar');
    const mainContent = document.querySelector('.main-content');
    
    if (sidebar && mainContent) {
        sidebar.classList.toggle('collapsed');
        mainContent.classList.toggle('expanded');
        
        // Save state to localStorage
        const isCollapsed = sidebar.classList.contains('collapsed');
        localStorage.setItem('sidebarCollapsed', isCollapsed);
    }
}

// Check sidebar state on load
document.addEventListener('DOMContentLoaded', () => {
    const isCollapsed = localStorage.getItem('sidebarCollapsed') === 'true';
    if (isCollapsed) {
        const sidebar = document.getElementById('sidebar');
        const mainContent = document.querySelector('.main-content');
        if (sidebar) sidebar.classList.add('collapsed');
        if (mainContent) mainContent.classList.add('expanded');
    }
});

// Handle auto-dismissing alerts (Server-side rendered)
document.addEventListener('DOMContentLoaded', () => {
    const alerts = document.querySelectorAll('.alert');
    alerts.forEach(alert => {
        setTimeout(() => {
            alert.style.opacity = '0';
            alert.style.transform = 'translateY(-10px)';
            setTimeout(() => alert.remove(), 300);
        }, 5000);
    });
});

// Modal Logic
function openModal(modalId) {
    const modal = document.getElementById(modalId);
    if (modal) {
        modal.classList.add('active');
        document.body.style.overflow = 'hidden'; // Prevent scrolling
    }
}

function closeModal(modalId) {
    const modal = document.getElementById(modalId);
    if (modal) {
        modal.classList.remove('active');
        document.body.style.overflow = 'auto';
        
        // Reset form if inside modal
        const form = modal.querySelector('form');
        if (form) form.reset();
        
        // Remove hidden fields dynamically added for edits
        const idField = modal.querySelector('input[name="studentId"]');
        if (idField) idField.removeAttribute('readonly');
    }
}

// Close modal when clicking outside content
document.addEventListener('click', (e) => {
    if (e.target.classList.contains('modal-overlay')) {
        closeModal(e.target.id);
    }
});

// Toast Notification Logic
function showToast(message, type = 'success') {
    let container = document.querySelector('.toast-container');
    if (!container) {
        container = document.createElement('div');
        container.className = 'toast-container';
        document.body.appendChild(container);
    }

    const toast = document.createElement('div');
    toast.className = `toast ${type}`;
    
    const icon = type === 'success' ? "<i class='bx bxs-check-circle'></i>" : "<i class='bx bxs-x-circle'></i>";
    toast.innerHTML = `<span style="font-size: 1.5rem; display: flex;">${icon}</span> <span>${message}</span>`;
    
    container.appendChild(toast);
    
    // Trigger animation
    setTimeout(() => toast.classList.add('show'), 10);
    
    // Auto remove
    setTimeout(() => {
        toast.classList.remove('show');
        setTimeout(() => toast.remove(), 400);
    }, 4000);
}

// Confirm Delete Interceptor
function confirmDelete(event, entityName) {
    if (!confirm(`Are you sure you want to delete this ${entityName}? This action cannot be undone.`)) {
        event.preventDefault();
        return false;
    }
    return true;
}

// Dynamic Edit Form Population
function populateEditModal(modalId, data) {
    const modal = document.getElementById(modalId);
    if (!modal) return;
    
    const form = modal.querySelector('form');
    if (!form) return;
    
    // Update form action to update endpoint
    const actionBase = form.getAttribute('action').split('/').slice(0, -1).join('/');
    form.setAttribute('action', `${actionBase}/update`);
    
    // Change modal title
    const title = modal.querySelector('.modal-title');
    if (title) title.innerText = 'Edit Record';

    // Populate fields
    for (const [key, value] of Object.entries(data)) {
        const input = form.elements[key];
        if (input) {
            input.value = value;
            if (key.endsWith('Id') && input.tagName !== 'SELECT') {
                input.setAttribute('readonly', 'true');
                input.style.backgroundColor = '#e9ecef';
            }
        }
    }
    
    openModal(modalId);
}

// Open modal for inserting
function openAddModal(modalId, endpointName) {
    const modal = document.getElementById(modalId);
    if (!modal) return;
    
    const form = modal.querySelector('form');
    if (form) {
        form.reset();
        const actionBase = form.getAttribute('action').split('/').slice(0, -2).join('/');
        form.setAttribute('action', `${actionBase}/${endpointName}/insert`);
        
        // Remove readonly from ID fields
        const idInputs = form.querySelectorAll('input[readonly]');
        idInputs.forEach(input => {
            input.removeAttribute('readonly');
            input.style.backgroundColor = '';
        });
    }
    
    const title = modal.querySelector('.modal-title');
    if (title) title.innerText = 'Add New Record';
    
    openModal(modalId);
}
