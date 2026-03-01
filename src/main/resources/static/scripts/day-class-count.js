function run(e){
    e.preventDefault();
    const c=document.getElementById('cnt').value;
    fetch(`/api/schedule/class-days?count=${encodeURIComponent(c)}`)
        .then(r=>r.json())
        .then(j=>{ sessionStorage.setItem('result',JSON.stringify(j,null,2)); location.href='result.html'; })
        .catch(err=>{ sessionStorage.setItem('result','Ошибка: '+err); location.href='result.html'; });
}