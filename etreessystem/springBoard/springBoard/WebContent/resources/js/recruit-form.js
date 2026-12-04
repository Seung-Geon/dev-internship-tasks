function newEducation() {
	return {
		eduSeq: 		"",
		seq: 			"",
		startPeriod: 	"",
		endPeriod: 		"",
		division: 		"",
		schoolName: 	"",
		location: 		"",
		major: 			"",
		grade: 			"",
		status: 		"C",
		_original:		{}
	};
}

function newCareer() {
	return {
		carSeq: 		"",
		seq: 			"",
		startPeriod: 	"",
		endPeriod: 		"",
		compName: 		"",
		task: 			"",
		location: 		"",
		status: 		"C",
		_original:		{}
		
	};
}

function newCertificate() {
	return {
		certSeq: 		"",
		seq: 			"",
		qualifiName: 	"",
		acquDate: 		"",
		organizeName: 	"",
		status:			"C",
		_original:		{}
	};
}

// 스냅샷 찍기
function stampOriginal(item) {
	var snap = {};
	Object.keys(item).forEach(function(k) {
		if (k !== "status" && k !== "_original") snap[k] = item[k];
	});
	
	item._original = snap;
	return item;
}

// 이건 currentItem이랑 비교하는게 아니라 스냅샷과 비교하게 변경 필요
function syncItem(item, currentItem) {
	
	if(!currentItem || !item) {
		return ;
	}	
	
	// 삭제 대상 또는 신규 생성은 값 유지
	if (item.status === "D" || item.status === "X") {
		return;
	}
	
	Object.keys(currentItem).forEach(function(key) {
		
		var currentValue = currentItem[key];
		if (currentValue === undefined || currentValue === null){
			return;
		}
		
		
		if(currentValue.trim() !== "") {
			if(key.includes("birth")) {
				// yyyyMMdd -> yyyy.MM.dd
				var tempValue = currentValue.replace(/\./g, "");
				if(tempValue.length === 8) { 
					currentValue = tempValue.slice(0, 4) + "." + tempValue.slice(4, 6) + "." + tempValue.slice(6);
				}
			}
			if(key.includes("phone")) {
				// 01000000000 -> 010-0000-0000
				var tempValue = currentValue.replace(/\-/g, "");
				if(tempValue.length === 11){
					currentValue = tempValue.slice(0,3) + "-" + tempValue.slice(3,7) + "-" + tempValue.slice(7);
				}
			}
		
			if(key.includes("Period") || key.includes("Date")) {
				// yyyyMM -> yyyy.MM
				var tempValue = currentValue.replace(".", "");
				if(tempValue.length === 6) {
					currentValue = tempValue.slice(0, 4) + "." + tempValue.slice(4);	
				}
			}
		}
		
		item[key] = currentValue;
	});
	
	if(item.status !== "C") {
		var original = item._original || {};
		var changed = Object.keys(currentItem).some(function(k) {
			var current = currentItem[k] || "";
			var ori = original[k] || "";
			
			return (current !== ori);
		});
		item.status = changed ? "U" : "R";
	}
	return;
}


// 보낼 데이터 정하기 
// R: DB에서 읽어온 것 그대로인 경우 제외, X: 생성했다 지운경우 제외
// 새로 생성했지만 공백이 있는 경우 제외
function buildSubmitList(list) {
	if(!Array.isArray(list)) {
		return [];
	}
	
	return list.filter(function (item) {
		if(!item) {
			return false;
		}
		
		if (item.status === "R" || item.status === "X") {
			return false;
		}
		
		var hasMeaningfulValue = Object.keys(item).some(function (key) {
		    if (key === "status" || key === "_original") {
		        return false;
		    }
			
			if (key === "seq" || key === "eduSeq" || key === "carSeq" || key === "certSeq") {
				return false;
			}
			
		    var val = item[key];
		    return val !== null && val !== undefined && String(val).trim() !== "";
		});
		
		if(!hasMeaningfulValue) {
			if (item.status === "C") {
				return false;
			}
			if (item.status === "U") {
				item.status = "D";
			}
		}
				
		return true;
	});
}


// 실제 데이터를 보낼때 스냅샷 제외하고 보내기
function toPayload(item) {
	var out = {};
	Object.keys(item).forEach(function(k) {
		if (k !== "_original") out[k] = item[k];
	});
	
	return out;
}
