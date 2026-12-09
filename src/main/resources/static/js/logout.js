// Cerrar sesión: botamos la "manilla" (token) y volvemos al login
document.getElementById('btnLogout').addEventListener('click', function () {
    localStorage.removeItem('token');
    localStorage.removeItem('rol');
    window.location.href = '/login';
});
