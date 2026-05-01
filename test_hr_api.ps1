# ================================================
# 人事调转离模块 API 集成测试脚本 (PowerShell)
# 使用方法: .\test_hr_api.ps1 -BaseUrl "http://localhost:8080" -Token "your_jwt_token"
# ================================================

param(
    [string]$BaseUrl = "http://localhost:8080",
    [string]$Token = ""
)

# 测试计数器
$script:TotalTests = 0
$script:PassedTests = 0
$script:FailedTests = 0

# 测试结果记录函数
function Test-Result {
    param(
        [string]$Name,
        [bool]$Success,
        [string]$Message = ""
    )

    $script:TotalTests++

    if ($Success) {
        Write-Host "[PASS] $Name" -ForegroundColor Green
        $script:PassedTests++
    } else {
        Write-Host "[FAIL] $Name: $Message" -ForegroundColor Red
        $script:FailedTests++
    }
}

# HTTP 请求函数
function Invoke-ApiRequest {
    param(
        [string]$Method,
        [string]$Endpoint,
        [string]$Data = $null
    )

    $headers = @{
        "Content-Type" = "application/json"
    }

    if ($Token) {
        $headers["Authorization"] = "Bearer $Token"
    }

    $uri = "$BaseUrl$Endpoint"

    try {
        if ($Data) {
            $response = Invoke-RestMethod -Uri $uri -Method $Method -Headers $headers -Body $Data -ErrorAction Stop
        } else {
            $response = Invoke-RestMethod -Uri $uri -Method $Method -Headers $headers -ErrorAction Stop
        }
        return $response
    } catch {
        return @{ error = $_.Exception.Message }
    }
}

# 主测试流程
Write-Host "========================================" -ForegroundColor Yellow
Write-Host "人事调转离模块 API 集成测试" -ForegroundColor Yellow
Write-Host "========================================" -ForegroundColor Yellow
Write-Host ""
Write-Host "基础URL: $BaseUrl"
Write-Host "Token: $($Token.Substring(0, [Math]::Min(20, $Token.Length)))..."
Write-Host ""

# ================================================
# 入职申请测试
# ================================================
Write-Host "1. 入职申请测试" -ForegroundColor Yellow
Write-Host "----------------------------------------"

# 创建入职申请
Write-Host "测试: 创建入职申请..."
$entryData = @{
    applicantName = "API测试员工"
    gender = 1
    phone = "13900139001"
    email = "api_test@example.com"
    deptId = 1
    positionName = "软件工程师"
    entryDate = "2026-04-15"
    probationMonths = 3
    salary = "15000"
    education = "本科"
    school = "测试大学"
    major = "计算机科学"
    submitNow = $false
} | ConvertTo-Json -Depth 10

$entryResult = Invoke-ApiRequest -Method "POST" -Endpoint "/hr/entry" -Data $entryData
$entryId = $entryResult.data

if ($entryId) {
    Test-Result -Name "创建入职申请" -Success $true
} else {
    Test-Result -Name "创建入职申请" -Success $false -Message ($entryResult | ConvertTo-Json -Compress)
}

# 查询入职申请列表
Write-Host "测试: 查询入职申请列表..."
$entryList = Invoke-ApiRequest -Method "GET" -Endpoint "/hr/entry/list?pageNum=1&pageSize=10"
if ($entryList.data -or $entryList.records) {
    Test-Result -Name "查询入职申请列表" -Success $true
} else {
    Test-Result -Name "查询入职申请列表" -Success $false -Message ($entryList | ConvertTo-Json -Compress)
}

# 查询入职申请详情
if ($entryId) {
    Write-Host "测试: 查询入职申请详情..."
    $entryDetail = Invoke-ApiRequest -Method "GET" -Endpoint "/hr/entry/$entryId"
    if ($entryDetail.data) {
        Test-Result -Name "查询入职申请详情" -Success $true
    } else {
        Test-Result -Name "查询入职申请详情" -Success $false -Message ($entryDetail | ConvertTo-Json -Compress)
    }
}

Write-Host ""

# ================================================
# 转正申请测试
# ================================================
Write-Host "2. 转正申请测试" -ForegroundColor Yellow
Write-Host "----------------------------------------"

# 创建转正申请
Write-Host "测试: 创建转正申请..."
$regularData = @{
    regularDate = "2026-04-15"
    workSummary = "试用期工作总结：完成了项目开发任务"
    achievements = "主要成果：独立完成了用户模块开发"
    selfEvaluation = "自我评价：工作认真负责"
    improvements = "改进方向：需要加强沟通能力"
    submitNow = $false
} | ConvertTo-Json -Depth 10

$regularResult = Invoke-ApiRequest -Method "POST" -Endpoint "/hr/regular" -Data $regularData
$regularId = $regularResult.data

if ($regularId) {
    Test-Result -Name "创建转正申请" -Success $true
} else {
    Test-Result -Name "创建转正申请" -Success $false -Message ($regularResult | ConvertTo-Json -Compress)
}

# 查询转正申请列表
Write-Host "测试: 查询转正申请列表..."
$regularList = Invoke-ApiRequest -Method "GET" -Endpoint "/hr/regular/list?pageNum=1&pageSize=10"
if ($regularList.data -or $regularList.records) {
    Test-Result -Name "查询转正申请列表" -Success $true
} else {
    Test-Result -Name "查询转正申请列表" -Success $false -Message ($regularList | ConvertTo-Json -Compress)
}

Write-Host ""

# ================================================
# 调动申请测试
# ================================================
Write-Host "3. 调动申请测试" -ForegroundColor Yellow
Write-Host "----------------------------------------"

# 创建调动申请
Write-Host "测试: 创建调动申请..."
$transferData = @{
    transferType = 1
    originalDeptId = 1
    originalPositionName = "软件工程师"
    targetDeptId = 2
    targetPositionName = "高级软件工程师"
    effectiveDate = "2026-04-15"
    transferReason = "部门业务调整"
    workHandover = "项目已交接完成"
    originalSalary = "15000"
    targetSalary = "20000"
    submitNow = $false
} | ConvertTo-Json -Depth 10

$transferResult = Invoke-ApiRequest -Method "POST" -Endpoint "/hr/transfer" -Data $transferData
$transferId = $transferResult.data

if ($transferId) {
    Test-Result -Name "创建调动申请" -Success $true
} else {
    Test-Result -Name "创建调动申请" -Success $false -Message ($transferResult | ConvertTo-Json -Compress)
}

# 查询调动申请列表
Write-Host "测试: 查询调动申请列表..."
$transferList = Invoke-ApiRequest -Method "GET" -Endpoint "/hr/transfer/list?pageNum=1&pageSize=10"
if ($transferList.data -or $transferList.records) {
    Test-Result -Name "查询调动申请列表" -Success $true
} else {
    Test-Result -Name "查询调动申请列表" -Success $false -Message ($transferList | ConvertTo-Json -Compress)
}

Write-Host ""

# ================================================
# 离职申请测试
# ================================================
Write-Host "4. 离职申请测试" -ForegroundColor Yellow
Write-Host "----------------------------------------"

# 创建离职申请
Write-Host "测试: 创建离职申请..."
$resignData = @{
    resignType = 1
    resignReason = "个人发展原因"
    expectedLeaveDate = "2026-05-15"
    workHandover = "工作交接说明"
    handoverItems = @(
        @{
            itemType = 1
            itemName = "项目交接"
            itemContent = "完成项目A交接"
        },
        @{
            itemType = 2
            itemName = "文档交接"
            itemContent = "技术文档已整理"
        }
    )
    submitNow = $false
} | ConvertTo-Json -Depth 10

$resignResult = Invoke-ApiRequest -Method "POST" -Endpoint "/hr/resign" -Data $resignData
$resignId = $resignResult.data

if ($resignId) {
    Test-Result -Name "创建离职申请" -Success $true
} else {
    Test-Result -Name "创建离职申请" -Success $false -Message ($resignResult | ConvertTo-Json -Compress)
}

# 查询离职申请列表
Write-Host "测试: 查询离职申请列表..."
$resignList = Invoke-ApiRequest -Method "GET" -Endpoint "/hr/resign/list?pageNum=1&pageSize=10"
if ($resignList.data -or $resignList.records) {
    Test-Result -Name "查询离职申请列表" -Success $true
} else {
    Test-Result -Name "查询离职申请列表" -Success $false -Message ($resignList | ConvertTo-Json -Compress)
}

# 查询离职申请详情
if ($resignId) {
    Write-Host "测试: 查询离职申请详情..."
    $resignDetail = Invoke-ApiRequest -Method "GET" -Endpoint "/hr/resign/$resignId"
    if ($resignDetail.data) {
        Test-Result -Name "查询离职申请详情(含交接清单)" -Success $true
    } else {
        Test-Result -Name "查询离职申请详情(含交接清单)" -Success $false -Message ($resignDetail | ConvertTo-Json -Compress)
    }
}

Write-Host ""

# ================================================
# 清理测试数据
# ================================================
Write-Host "5. 清理测试数据" -ForegroundColor Yellow
Write-Host "----------------------------------------"

if ($entryId) {
    Write-Host "删除入职申请 ID: $entryId"
    Invoke-ApiRequest -Method "DELETE" -Endpoint "/hr/entry/$entryId" | Out-Null
}

if ($regularId) {
    Write-Host "删除转正申请 ID: $regularId"
    Invoke-ApiRequest -Method "DELETE" -Endpoint "/hr/regular/$regularId" | Out-Null
}

if ($transferId) {
    Write-Host "删除调动申请 ID: $transferId"
    Invoke-ApiRequest -Method "DELETE" -Endpoint "/hr/transfer/$transferId" | Out-Null
}

if ($resignId) {
    Write-Host "删除离职申请 ID: $resignId"
    Invoke-ApiRequest -Method "DELETE" -Endpoint "/hr/resign/$resignId" | Out-Null
}

Write-Host "测试数据清理完成" -ForegroundColor Green
Write-Host ""

# ================================================
# 测试结果汇总
# ================================================
Write-Host "========================================" -ForegroundColor Yellow
Write-Host "测试结果汇总" -ForegroundColor Yellow
Write-Host "========================================" -ForegroundColor Yellow
Write-Host ""
Write-Host "总测试数: $script:TotalTests"
Write-Host "通过: $script:PassedTests" -ForegroundColor Green
Write-Host "失败: $script:FailedTests" -ForegroundColor Red
Write-Host ""

if ($script:FailedTests -eq 0) {
    Write-Host "所有测试通过!" -ForegroundColor Green
    exit 0
} else {
    Write-Host "有测试失败，请检查日志" -ForegroundColor Red
    exit 1
}
