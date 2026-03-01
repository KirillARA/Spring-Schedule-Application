window.onload = () => {
    fetch('/api/schedule/teachers/all')
        .then(r => r.json())
        .then(teachers => {
            const sel = document.getElementById('teacherId');
            sel.innerHTML = '';
            teachers.forEach(t => {
                sel.insertAdjacentHTML('beforeend',
                    `<option value="${t.id}">${t.fullName}</option>`);
            });
        });

    fetch('/api/schedule/subjects/all')
        .then(r => r.json())
        .then(subjects => {
            const sel = document.getElementById('subjectId');
            sel.innerHTML = '';
            subjects.forEach(s => {
                sel.insertAdjacentHTML('beforeend',
                    `<option value="${s.id}">${s.name}</option>`);
            });
        });
};

function submitForm(e){
    e.preventDefault();
    const day       = sessionStorage.getItem('selectedDay');
    const time      = sessionStorage.getItem('selectedTime');
    const teacherId = document.getElementById('teacherId').value;
    const subjectId = document.getElementById('subjectId').value;
    const room      = document.getElementById('room').value;

    const body = `day=${encodeURIComponent(day)}&time=${encodeURIComponent(time)}&teacherId=${teacherId}&subjectId=${subjectId}&room=${encodeURIComponent(room)}`;

    fetch('/api/schedule/add-class', {
        method : 'POST',
        headers: { 'Content-Type':'application/x-www-form-urlencoded' },
        body
    })
        .then(r => r.text())
        .then(t => {
            alert("Занятие успешно добавлено!");
            window.location.href = "index.html";
        })
        .catch(e => alert("Ошибка при добавлении занятия"));
}