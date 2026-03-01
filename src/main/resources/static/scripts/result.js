window.onload = function () {
    const raw = sessionStorage.getItem('result');
    let result;
    try {
        result = JSON.parse(raw);
    } catch {
        document.getElementById('output').textContent = raw || 'Нет данных для отображения.';
        sessionStorage.removeItem('result');
        return;
    }

    const output = document.getElementById('output');
    output.innerHTML = '';

    if (Array.isArray(result) && result.length > 0) {
        if (typeof result[0] === 'object' && !Array.isArray(result[0])) {
            // Отображение как таблицы (если элементы — объекты)
            const table = document.createElement('table');
            table.classList.add('result-table');

            const headers = Object.keys(result[0]);
            const thead = document.createElement('thead');
            const headRow = document.createElement('tr');
            headers.forEach(h => {
                const th = document.createElement('th');
                th.textContent = h;
                headRow.appendChild(th);
            });
            thead.appendChild(headRow);
            table.appendChild(thead);

            const tbody = document.createElement('tbody');
            result.forEach(row => {
                const tr = document.createElement('tr');
                headers.forEach(h => {
                    const td = document.createElement('td');
                    td.textContent = typeof row[h] === 'object' ? JSON.stringify(row[h]) : row[h];
                    tr.appendChild(td);
                });
                tbody.appendChild(tr);
            });
            table.appendChild(tbody);
            output.appendChild(table);
        } else {
            // Если массив строк — отображаем списком
            const ul = document.createElement('ul');
            result.forEach(item => {
                const li = document.createElement('li');
                li.textContent = item;
                ul.appendChild(li);
            });
            output.appendChild(ul);
        }
    } else {
        output.textContent = 'Нет данных для отображения.';
    }

    sessionStorage.removeItem('result');
};