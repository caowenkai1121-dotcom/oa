# 发票管理模块自动化测试脚本 (PowerShell)
$BaseURL = 'http://localhost:8080/api'
$Token = ''
$PassCount = 0
$FailCount = 0

function Print-Result($TestName, $Result) {
    if ($Result -eq 0) {
        Write-Host "[PASS] $TestName" -ForegroundColor Green
        $script:PassCount++
    } else {
        Write-Host "[FAIL] $TestName" -ForegroundColor Red
        $script:FailCount++
    }
}

Write-Host '发票管理模块自动化测试' -ForegroundColor Yellow
Write-Host '============================================'

# 1. 测试用户登录
Write-Host ''
Write-Host '1. 测试用户登录' -ForegroundColor Yellow
$LoginBody = @{
    username = 'admin'
    password = 'admin123'
} | ConvertTo-Json

$LoginResponse = Invoke-RestMethod -Uri "$BaseURL/auth/login" -Method Post -Body $LoginBody -ContentType 'application/json'
$Token = $LoginResponse.data.token

if ($Token) {
    Print-Result '用户登录' 0
    Write-Host "Token: $($Token.Substring(0, [Math]::Min(50, $Token.Length)))..."
} else {
    Print-Result '用户登录' 1
    exit 1
}

# 设置认证头
$Headers = @{
    Authorization = "Bearer $Token"
}

# 2. 测试获取发票列表
Write-Host ''
Write-Host '2. 测试获取发票列表' -ForegroundColor Yellow
$PageUrl = $BaseURL + '/invoice/page?pageNum=1&pageSize=10'
$PageResponse = Invoke-RestMethod -Uri $PageUrl -Method Get -Headers $Headers
Write-Host "响应: code=$($PageResponse.code), total=$($PageResponse.data.total)"
if ($PageResponse.code -eq 200) {
    Print-Result '获取发票列表' 0
} else {
    Print-Result '获取发票列表' 1
}

# 3. 测试手动录入发票
Write-Host ''
Write-Host '3. 测试手动录入发票' -ForegroundColor Yellow
$SaveBody = @{
    invoiceNo = 'TEST12345678'
    invoiceCode = '1100201130'
    invoiceType = 1
    invoiceTitle = '测试公司'
    amount = 1000.00
    taxAmount = 130.00
    totalAmount = 1130.00
    invoiceDate = '2026-04-01'
    sellerName = '销方公司'
    sellerTaxNo = '91110000000000000X'
    buyerName = '购方公司'
    buyerTaxNo = '91110000000000001Y'
    remark = '自动化测试发票'
} | ConvertTo-Json

$InvoiceId = $null
try {
    $SaveResponse = Invoke-RestMethod -Uri "$BaseURL/invoice/save" -Method Post -Body $SaveBody -Headers $Headers -ContentType 'application/json'
    Write-Host "响应: code=$($SaveResponse.code)"
    $InvoiceId = $SaveResponse.data.id
    if ($SaveResponse.code -eq 200) {
        Print-Result '手动录入发票' 0
        Write-Host "发票ID: $InvoiceId"
    } else {
        Print-Result '手动录入发票' 1
    }
} catch {
    Write-Host "错误: $_"
    Print-Result '手动录入发票' 1
}

# 4. 测试获取发票详情
Write-Host ''
Write-Host '4. 测试获取发票详情' -ForegroundColor Yellow
if ($InvoiceId) {
    $DetailResponse = Invoke-RestMethod -Uri "$BaseURL/invoice/$InvoiceId" -Method Get -Headers $Headers
    Write-Host "响应: code=$($DetailResponse.code), invoiceNo=$($DetailResponse.data.invoiceNo)"
    if ($DetailResponse.code -eq 200) {
        Print-Result '获取发票详情' 0
    } else {
        Print-Result '获取发票详情' 1
    }
} else {
    Print-Result '获取发票详情' 1
    Write-Host '跳过：没有有效的发票ID'
}

# 5. 测试更新发票
Write-Host ''
Write-Host '5. 测试更新发票' -ForegroundColor Yellow
if ($InvoiceId) {
    $UpdateBody = @{
        id = $InvoiceId
        invoiceNo = 'TEST12345678'
        invoiceCode = '1100201130'
        invoiceType = 1
        invoiceTitle = '测试公司-已修改'
        amount = 2000.00
        taxAmount = 260.00
        totalAmount = 2260.00
        invoiceDate = '2026-04-01'
        sellerName = '销方公司-已修改'
        sellerTaxNo = '91110000000000000X'
        buyerName = '购方公司'
        buyerTaxNo = '91110000000000001Y'
        remark = '自动化测试发票-已修改'
    } | ConvertTo-Json

    $UpdateResponse = Invoke-RestMethod -Uri "$BaseURL/invoice" -Method Put -Body $UpdateBody -Headers $Headers -ContentType 'application/json'
    Write-Host "响应: code=$($UpdateResponse.code), invoiceTitle=$($UpdateResponse.data.invoiceTitle)"
    if ($UpdateResponse.code -eq 200) {
        Print-Result '更新发票' 0
    } else {
        Print-Result '更新发票' 1
    }
} else {
    Print-Result '更新发票' 1
    Write-Host '跳过：没有有效的发票ID'
}

# 6. 测试搜索发票
Write-Host ''
Write-Host '6. 测试搜索发票' -ForegroundColor Yellow
$SearchUrl = $BaseURL + '/invoice/page?invoiceNo=TEST12345678'
$SearchResponse = Invoke-RestMethod -Uri $SearchUrl -Method Get -Headers $Headers
Write-Host "响应: code=$($SearchResponse.code), total=$($SearchResponse.data.total)"
if ($SearchResponse.code -eq 200 -and $SearchResponse.data.total -gt 0) {
    Print-Result '搜索发票' 0
} else {
    Print-Result '搜索发票' 1
}

# 7. 测试审核发票
Write-Host ''
Write-Host '7. 测试审核发票' -ForegroundColor Yellow
if ($InvoiceId) {
    $AuditUrl = $BaseURL + "/invoice/audit/$InvoiceId" + '?status=1&auditRemark=自动化测试审核通过'
    $AuditResponse = Invoke-RestMethod -Uri $AuditUrl -Method Post -Headers $Headers
    Write-Host "响应: code=$($AuditResponse.code), status=$($AuditResponse.data.status)"
    if ($AuditResponse.code -eq 200) {
        Print-Result '审核发票' 0
    } else {
        Print-Result '审核发票' 1
    }
} else {
    Print-Result '审核发票' 1
    Write-Host '跳过：没有有效的发票ID'
}

# 8. 测试录入第二张发票
Write-Host ''
Write-Host '8. 测试录入第二张发票' -ForegroundColor Yellow
$Save2Body = @{
    invoiceNo = 'TEST87654321'
    invoiceCode = '1100201131'
    invoiceType = 2
    invoiceTitle = '测试公司2'
    amount = 500.00
    taxAmount = 65.00
    totalAmount = 565.00
    invoiceDate = '2026-04-01'
    sellerName = '销方公司2'
    buyerName = '购方公司2'
    remark = '批量删除测试'
} | ConvertTo-Json

$InvoiceId2 = $null
try {
    $Save2Response = Invoke-RestMethod -Uri "$BaseURL/invoice/save" -Method Post -Body $Save2Body -Headers $Headers -ContentType 'application/json'
    $InvoiceId2 = $Save2Response.data.id
    Write-Host "响应: code=$($Save2Response.code)"
    if ($Save2Response.code -eq 200) {
        Print-Result '录入第二张发票' 0
        Write-Host "发票ID2: $InvoiceId2"
    } else {
        Print-Result '录入第二张发票' 1
    }
} catch {
    Write-Host "错误: $_"
    Print-Result '录入第二张发票' 1
}

# 9. 测试批量删除发票
Write-Host ''
Write-Host '9. 测试批量删除发票' -ForegroundColor Yellow
if ($InvoiceId2) {
    $BatchDeleteBody = @($InvoiceId2) | ConvertTo-Json
    $BatchDeleteResponse = Invoke-RestMethod -Uri "$BaseURL/invoice/batch" -Method Delete -Body $BatchDeleteBody -Headers $Headers -ContentType 'application/json'
    Write-Host "响应: code=$($BatchDeleteResponse.code)"
    if ($BatchDeleteResponse.code -eq 200) {
        Print-Result '批量删除发票' 0
    } else {
        Print-Result '批量删除发票' 1
    }
} else {
    Print-Result '批量删除发票' 1
    Write-Host '跳过：没有有效的发票ID'
}

# 10. 测试导出发票Excel
Write-Host ''
Write-Host '10. 测试导出发票Excel' -ForegroundColor Yellow
try {
    $ExportUrl = $BaseURL + '/invoice/export'
    Invoke-WebRequest -Uri $ExportUrl -Method Get -Headers $Headers -OutFile "$env:TEMP\invoice_export.xlsx"
    Print-Result '导出发票Excel' 0
    Write-Host "文件已保存到 $env:TEMP\invoice_export.xlsx"
} catch {
    Print-Result '导出发票Excel' 1
}

# 打印测试汇总
Write-Host '============================================'
Write-Host ''
Write-Host '测试汇总' -ForegroundColor Yellow
Write-Host "通过: $PassCount"
Write-Host "失败: $FailCount"
Write-Host "总计: $($PassCount + $FailCount)"
Write-Host '============================================'

if ($FailCount -eq 0) {
    Write-Host '所有测试通过！' -ForegroundColor Green
    exit 0
} else {
    Write-Host '存在失败的测试用例' -ForegroundColor Red
    exit 1
}
