const table = document.getElementById('courseTable');
const tbody = document.getElementById('courseBody');
const message = document.getElementById('message');

async function loadCourses() {
    try {
        const response = await fetch('./api/courses', {credentials: 'same-origin'});
        const result = await response.json();

        if (response.status === 401 || result.code === 'UNAUTHORIZED') {
            window.location.href = 'index.html';
            return;
        }
        if (!response.ok || result.code !== 'SUCCESS') {
            message.textContent = result.message || '加载失败';
            return;
        }

        const courses = result.data || [];
        tbody.textContent = '';
        if (courses.length === 0) {
            message.textContent = '暂无可选课程';
            table.hidden = true;
            return;
        }

        for (const course of courses) {
            const row = document.createElement('tr');
            row.appendChild(cell(course.courseId));
            row.appendChild(cell(course.courseName));
            row.appendChild(cell(course.teacherName));
            row.appendChild(cell(String(course.credits)));
            row.appendChild(cell(String(course.capacity)));
            row.appendChild(cell(String(course.remaining)));
            tbody.appendChild(row);
        }
        table.hidden = false;
    } catch (error) {
        message.textContent = '网络错误，请稍后重试';
    }
}

function cell(text) {
    const td = document.createElement('td');
    td.textContent = text;
    return td;
}

loadCourses();
