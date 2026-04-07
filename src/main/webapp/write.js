(function(){
	var form = document.querySelector('form[action*="writeProcess.do"]');
		if(!form) return; //폼 없으면 종료
	var fileInput = form.querySelector('input[name="image"]');
		if(!fileInput) return; //이미지 없으면 종료
	var maxBytes = 5 * 1024 * 1024; //최대 용량 설정
		form.addEventListener('submit', function(e){
			var f = fileInput.files && fileInput.files[0]; //첫번째 파일을 가져온다.
			if(f && f.size > maxBytes){
				e.preventDefault();
				alert('Image must be SMB or smaller.');
			}
		});

})();
/* (function () { ... })(); 제이쿼리 아님 즉시 실행 함수 페이지 로드 되자마자 실행, 전역변수 오염 방지*/
/* 페이지 로드 -> 코드 실행 -> 폼찾고 -> 파일 선택 -> 제출 누름 -> 5mb 초과면 제출 막음 */