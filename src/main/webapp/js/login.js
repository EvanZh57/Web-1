const form = document.getElementById('loginForm');
const message = document.getElementById('message');

form.addEventListener('submit', async (event) => {
    event.preventDefault();
    message.textContent = '';

    const studentId = document.getElementById('studentId').value;
    const password = document.getElementById('password').value;

    try {
        const response = await fetch('./api/login', {
            method: 'POST',
            headers: {'Content-Type': 'application/x-www-form-urlencoded; charset=UTF-8'},
            body: new URLSearchParams({studentId, password}),
            credentials: 'same-origin'
        });
        const result = await response.json();

        if (response.ok && result.code === 'SUCCESS') {
            window.location.href = 'courses.html';
            return;
        }
        message.textContent = result.message || '登录失败';
    } catch (error) {
        message.textContent = '网络错误，请稍后重试';
    }
});
