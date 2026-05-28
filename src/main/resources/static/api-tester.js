// Screening PreCheck API 端點定義
const ENDPOINTS = {
    'entry-check': {
        method: 'POST',
        path: '/api/v1/prechecks/entry-check/compat',
        description: 'Entry Check 相容端點',
        template: {
            flightNo: 'CI101',
            flightDate: '20260413093000',
            mainDocNo: 'P1234567',
            mainDocType: 'P',
            nationality: 'TWN',
            gender: 0,
            dateOfBirth: '19900101',
            passengerType: 1,
            immigrationType: 1,
            departAirport: 'NRT',
            arriveAirport: 'TPE',
            portNo: 1,
            systemType: 'APP',
            terminalId: 101,
            terminalIp: '10.0.0.1',
            userId: 'api-user',
            passengerEnName: 'LIN MING',
            mainDocExpiryDate: '20301231',
            pnrRecord: ''
        },
        description_full: 'Entry Check 相容端點，用於入境旅客檢查。<br>gender: 0=M, 1=F, 2=X<br>passengerType: 1=FL, 2=FM, 3=DDU, 4=DDT'
    },
    'exit-check': {
        method: 'POST',
        path: '/api/v1/prechecks/exit-check/compat',
        description: 'Exit Check 相容端點',
        template: {
            "flightNo": "CI101",
            "flightDate": "20260413093000",
            "mainDocNo": "P1234567",
            "mainDocType": "P",
            "nationality": "TWN",
            "gender": 0,
            "dateOfBirth": "19900101",
            "passengerType": 1,
            "immigrationType": 5,
            "departAirport": "NRT",
            "arriveAirport": "TPE",
            "portNo": 1,
            "systemType": "APP",
            "terminalId": 101,
            "terminalIp": "10.0.0.1",
            "userId": "api-user",
            "passengerEnName": "LIN MING",
            "mainDocExpiryDate": "20301231",
            "pnrRecord": ""
        },
        description_full: 'Exit Check 相容端點，用於出境旅客檢查。'
    },
    'accurate-match': {
        method: 'POST',
        path: '/api/v1/prechecks/accurate-match/compat',
        description: 'Accurate Match 相容端點',
        template: {
            birthDate: '19800102',
            englishName: 'WANG DA MING',
            gender: '0',
            nation: '35',
            passportNo: 'P7654321',
            systemType: 'APP',
            txn: 'TXN-ACC'
        },
        description_full: 'Accurate Match 相容端點，進行精確個資比對。'
    },
    'acc-match-out': {
        method: 'POST',
        path: '/api/v1/prechecks/acc-match-out/compat',
        description: 'Acc Match Out 相容端點',
        template: {
            birthDate: '19900101',
            englishName: 'LIN MING',
            gender: '0',
            nation: 'TWN',
            passportNo: 'P1234567',
            systemType: '',
            txn: 'TXN-OUT',
            chineseName: '林明',
            firstReceiveNo: '',
            immigrationType: '',
            mainlandIdNo: '',
            overseaIdNo: '',
            passengerId: '',
            personId: '',
            residentIdNo: ''
        },
        description_full: 'Acc Match Out 相容端點，出國旅客的精確比對。'
    },
    'fz-match-out': {
        method: 'POST',
        path: '/api/v1/prechecks/fz-match-out/compat',
        description: 'Fz Match Out 相容端點',
        template: {
            birthDate: '19900101',
            englishName: 'LIN MING',
            gender: '0',
            nation: 'TWN',
            passportNo: 'P1234567',
            systemType: '',
            txn: 'TXN-FZ-OUT',
            chineseName: '林明',
            firstReceiveNo: '',
            immigrationType: '',
            mainlandIdNo: '',
            overseaIdNo: '',
            passengerId: '',
            personId: '',
            residentIdNo: ''
        },
        description_full: 'Fz Match Out 相容端點，模糊比對出國旅客。'
    },
    'fuzzy-match': {
        method: 'POST',
        path: '/api/v1/prechecks/fuzzy-match/compat',
        description: 'Fuzzy Match 相容端點',
        template: {
            birthDate: '19800102',
            englishName: 'WANG DA MING',
            gender: '0',
            nation: '0035',
            passportNo: 'P7654321',
            immigrationType: '1',
            systemType: 'APP',
            txn: 'TXN-FUZZY'
        },
        description_full: 'Fuzzy Match 相容端點，進行模糊個資比對。'
    },
    'txn-nia-check': {
        method: 'POST',
        path: '/api/v1/prechecks/txn-nia-check/compat',
        description: 'Txn NIA Check 相容端點',
        template: {
            dateOfBirth: '19800102',
            flightDate: '20260413093000',
            flightNo: 'C123',
            gender: '0',
            immigrateType: '1',
            nationality: 'ROC',
            passengerChnName: '王大明',
            passengerEnName: 'WANG DA MING',
            passportNo: 'P7654321',
            permitNo: '',
            personId: '',
            portNo: '35',
            txn: 'TXN-NIA'
        },
        description_full: 'Txn NIA Check 相容端點，NIA 交易檢查。'
    },
    'pre-check': {
        method: 'POST',
        path: '/api/v1/prechecks/pre-check/compat',
        description: 'Pre Check 相容端點',
        template: {
            flightNo: 'C123',
            flightDate: '20260413093000',
            mainDocNo: 'P7654321',
            mainDocType: 'P',
            mainDocExpiryDate: '20300101',
            nationality: 'ROC',
            passengerChnName: '王大明',
            passengerEnName: 'WANG DA MING',
            gender: 0,
            dateOfBirth: '19800102',
            passengerType: 1,
            immigrationType: 1,
            departAirport: 'HKG',
            arriveAirport: 'KHH',
            portNo: 35,
            systemType: 'WEBAPIS',
            terminalId: '',
            terminalIp: '',
            terminalTime: '',
            userId: 'APS0000001',
            cruiseGroup: 'N',
            pnrRecord: ''
        },
        description_full: 'Pre Check 相容端點，WebApis PreCheck 服務。'
    },
    'pre-fuzzy-match': {
        method: 'POST',
        path: '/api/v1/prechecks/pre-fuzzy-match/compat',
        description: 'Pre Fuzzy Match 相容端點',
        template: {
            birthDate: '19800102',
            englishName: 'WANG DA MING',
            gender: '0',
            nation: '0035',
            passportNo: 'P7654321',
            immigrationType: '1',
            systemType: 'WEBAPIS',
            txn: 'TXN-WEBAPIS-FZ'
        },
        description_full: 'Pre Fuzzy Match 相容端點，WebApis 模糊比對服務。'
    }
};

let currentEndpoint = null;

// 初始化
document.addEventListener('DOMContentLoaded', function() {
    initializeEndpoints();
    
    document.getElementById('endpoint-select').addEventListener('change', function() {
        const key = this.value;
        if (key) {
            currentEndpoint = ENDPOINTS[key];
            updateUI();
        } else {
            clearUI();
        }
    });
});

// 初始化端點下拉菜單
function initializeEndpoints() {
    const select = document.getElementById('endpoint-select');
    Object.keys(ENDPOINTS).forEach(function(key) {
        const option = document.createElement('option');
        option.value = key;
        option.textContent = ENDPOINTS[key].description + ' (' + ENDPOINTS[key].method + ')';
        select.appendChild(option);
    });
}

// 更新 UI
function updateUI() {
    if (!currentEndpoint) return;
    
    // 更新請求體
    const requestBody = document.getElementById('request-body');
    requestBody.value = JSON.stringify(currentEndpoint.template, null, 2);
    
    // 更新端點信息
    const infoContainer = document.getElementById('endpoint-info-container');
    infoContainer.innerHTML =
        '<div class="endpoint-info">' +
            '<p><strong>方法：</strong> <code>' + currentEndpoint.method + '</code></p>' +
            '<p><strong>路徑：</strong> <code>' + currentEndpoint.path + '</code></p>' +
            '<p><strong>說明：</strong> ' + currentEndpoint.description_full + '</p>' +
        '</div>';
    
    // 清除響應
    document.getElementById('response-section').innerHTML = '';
    document.getElementById('copy-response-btn-container').innerHTML = '';
    document.getElementById('request-status').innerHTML = '';
    document.getElementById('request-status').className = 'status';
}

// 清除 UI
function clearUI() {
    document.getElementById('request-body').value = '';
    document.getElementById('endpoint-info-container').innerHTML = '';
    document.getElementById('response-section').innerHTML = '';
    document.getElementById('copy-response-btn-container').innerHTML = '';
    document.getElementById('request-status').innerHTML = '';
    document.getElementById('request-status').className = 'status';
}

// 清除請求
function clearRequest() {
    document.getElementById('request-body').value = '';
    document.getElementById('response-section').innerHTML = '';
    document.getElementById('copy-response-btn-container').innerHTML = '';
    document.getElementById('request-status').innerHTML = '';
    document.getElementById('request-status').className = 'status';
}

// 複製請求到剪貼板
function copyRequestToClipboard() {
    const requestBody = document.getElementById('request-body').value;
    if (!requestBody.trim()) {
        showStatus('request-status', '請求體為空', 'error');
        return;
    }
    
    navigator.clipboard.writeText(requestBody).then(function() {
        showStatus('request-status', '✅ 已複製請求體到剪貼板', 'success');
    }).catch(function() {
        showStatus('request-status', '❌ 複製失敗', 'error');
    });
}

// 複製響應到剪貼板
function copyResponseToClipboard() {
    const responseText = document.getElementById('response-body-text').innerText;
    navigator.clipboard.writeText(responseText).then(function() {
        showStatus('request-status', '✅ 已複製響應到剪貼板', 'success');
    }).catch(function() {
        showStatus('request-status', '❌ 複製失敗', 'error');
    });
}

// 發送請求
function sendRequest() {
    if (!currentEndpoint) {
        showStatus('request-status', '❌ 請先選擇端點', 'error');
        return;
    }
    
    const requestBody = document.getElementById('request-body').value.trim();
    if (!requestBody) {
        showStatus('request-status', '❌ 請求體不能為空', 'error');
        return;
    }
    
    // 驗證 JSON 格式
    let jsonData;
    try {
        jsonData = JSON.parse(requestBody);
    } catch (e) {
        showStatus('request-status', '❌ JSON 格式錯誤: ' + e.message, 'error');
        return;
    }

    // Entry/Exit compat 會驗證 passengerEnName 為必填（@NotBlank），先在前端擋掉避免 PC400。
    const isEntryOrExitCompat = currentEndpoint.path === '/api/v1/prechecks/entry-check/compat'
        || currentEndpoint.path === '/api/v1/prechecks/exit-check/compat';
    if (isEntryOrExitCompat && isBlank(jsonData.passengerEnName)) {
        showStatus('request-status', '❌ passengerEnName 不能為空（Entry/Exit Check 必填）', 'error');
        return;
    }
    
    // 開始請求
    const sendBtn = document.getElementById('send-btn');
    const originalText = sendBtn.innerText;
    sendBtn.disabled = true;
    sendBtn.innerHTML = '<span class="loading-spinner"></span>發送中...';
    
    showStatus('request-status', '📡 正在發送請求...', 'loading');

    const baseUrlSelect = document.getElementById('base-url-select');
    const baseUrlKey = baseUrlSelect && baseUrlSelect.value ? baseUrlSelect.value : '1';

    fetch(currentEndpoint.path, {
        method: currentEndpoint.method,
        headers: {
            'Content-Type': 'application/json',
            'X-Base-Url-Key': baseUrlKey
        },
        body: requestBody
    }).then(function(response) {
        return response.json().catch(function() {
            return { message: '無法解析響應為 JSON' };
        }).then(function(responseData) {
            return { response: response, responseData: responseData };
        });
    }).then(function(result) {
        const response = result.response;
        const responseData = result.responseData;

        displayResponse(response.status, responseData);

        if (response.ok) {
            showStatus('request-status', '✅ 請求成功 (HTTP ' + response.status + ')', 'success');
        } else {
            showStatus('request-status', '❌ 請求失敗 (HTTP ' + response.status + ')', 'error');
        }
    }).catch(function(error) {
        showStatus('request-status', '❌ 請求錯誤: ' + error.message, 'error');
        document.getElementById('response-section').innerHTML =
            '<div class="response-section">' +
                '<h3>❌ 錯誤詳情</h3>' +
                '<div class="json-viewer">' + escapeHtml(error.message) + '</div>' +
            '</div>';
    }).finally(function() {
        sendBtn.disabled = false;
        sendBtn.innerText = originalText;
    });
}

// 顯示響應
function displayResponse(statusCode, data) {
    const responseSection = document.getElementById('response-section');
    const isSuccess = statusCode >= 200 && statusCode < 300;
    
    let htmlContent =
        '<div class="response-section">' +
            '<h3>📥 回應內容</h3>' +
            '<div class="response-code ' + (isSuccess ? 'success' : 'error') + '">' +
                'HTTP ' + statusCode + ' ' + getStatusText(statusCode) +
            '</div>';
    
    if (data) {
        const jsonString = JSON.stringify(data, null, 2);
        htmlContent += '<div class="json-viewer" id="response-body-text">' + formatJson(jsonString) + '</div>';
    }
    
    htmlContent += '</div>';
    
    responseSection.innerHTML = htmlContent;
    
    // 添加複製按鈕
    const copyContainer = document.getElementById('copy-response-btn-container');
    copyContainer.innerHTML = '<button class="copy-btn" onclick="copyResponseToClipboard()">📋 複製響應</button>';
}

// 格式化 JSON 為著色 HTML
function formatJson(jsonString) {
    return jsonString
        .replace(/&/g, '&amp;')
        .replace(/</g, '&lt;')
        .replace(/>/g, '&gt;')
        .replace(/("(\\u[a-zA-Z0-9]{4}|\\[^u]|[^\\"])*"(\s*:)?|\b(true|false|null)\b|-?\d+(?:\.\d*)?(?:[eE][+\-]?\d+)?)/g, function(match) {
            let cls = 'json-number';
            if (/^"/.test(match)) {
                if (/:$/.test(match)) {
                    cls = 'json-key';
                } else {
                    cls = 'json-string';
                }
            } else if (/true|false/.test(match)) {
                cls = 'json-boolean';
            } else if (/null/.test(match)) {
                cls = 'json-null';
            }
            return '<span class="' + cls + '">' + match + '</span>';
        });
}

// 獲取 HTTP 狀態文本
function getStatusText(code) {
    const statusTexts = {
        200: 'OK',
        201: 'Created',
        202: 'Accepted',
        204: 'No Content',
        400: 'Bad Request',
        401: 'Unauthorized',
        403: 'Forbidden',
        404: 'Not Found',
        500: 'Internal Server Error',
        502: 'Bad Gateway',
        503: 'Service Unavailable'
    };
    return statusTexts[code] || 'Unknown';
}

// 顯示狀態信息
function showStatus(elementId, message, type) {
    const element = document.getElementById(elementId);
    element.innerHTML = message;
    element.className = 'status ' + type;
}

// HTML 轉意
function escapeHtml(text) {
    const map = {
        '&': '&amp;',
        '<': '&lt;',
        '>': '&gt;',
        '"': '&quot;',
        "'": '&#039;'
    };
    return text.replace(/[&<>"']/g, function(m) {
        return map[m];
    });
}

function isBlank(value) {
    return value === null || value === undefined || String(value).trim() === '';
}
