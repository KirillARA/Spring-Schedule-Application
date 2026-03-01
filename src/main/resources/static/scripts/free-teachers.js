function load(e){
    e.preventDefault();
    const day=document.getElementById('day').value;
    fetch(`/api/schedule/free-teachers?day=${encodeURIComponent(day)}`)
        .then(r=>r.json())
        .then(j=>{ sessionStorage.setItem('result',JSON.stringify(j,null,2)); location.href='result.html'; })
        .catch(err=>{ sessionStorage.setItem('result','Ошибка: '+err); location.href='result.html'; });
}