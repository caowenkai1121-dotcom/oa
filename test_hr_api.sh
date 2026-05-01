#!/bin/bash

# ================================================
# 人事调转离模块 API 集成测试脚本
# 使用方法: ./test_hr_api.sh [base_url] [token]
# 示例: ./test_hr_api.sh http://localhost:8080 "your_jwt_token"
# ================================================

# 配置
BASE_URL="${1:-http://localhost:8080}"
TOKEN="${2:-}"

# 颜色输出
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# 测试计数器
TOTAL_TESTS=0
PASSED_TESTS=0
FAILED_TESTS=0

# 测试结果记录
test_result() {
    local name="$1"
    local success="$2"
    local message="$3"

    TOTAL_TESTS=$((TOTAL_TESTS + 1))

    if [ "$success" = "true" ]; then
        echo -e "${GREEN}[PASS]${NC} $name"
        PASSED_TESTS=$((PASSED_TESTS + 1))
    else
        echo -e "${RED}[FAIL]${NC} $name: $message"
        FAILED_TESTS=$((FAILED_TESTS + 1))
    fi
}

# HTTP 请求函数
http_request() {
    local method="$1"
    local endpoint="$2"
    local data="$3"

    if [ -n "$TOKEN" ]; then
        if [ -n "$data" ]; then
            curl -s -X "$method" "${BASE_URL}${endpoint}" \
                -H "Content-Type: application/json" \
                -H "Authorization: Bearer $TOKEN" \
                -d "$data"
        else
            curl -s -X "$method" "${BASE_URL}${endpoint}" \
                -H "Content-Type: application/json" \
                -H "Authorization: Bearer $TOKEN"
        fi
    else
        if [ -n "$data" ]; then
            curl -s -X "$method" "${BASE_URL}${endpoint}" \
                -H "Content-Type: application/json" \
                -d "$data"
        else
            curl -s -X "$method" "${BASE_URL}${endpoint}" \
                -H "Content-Type: application/json"
        fi
    fi
}

# 检查服务是否运行
echo -e "${YELLOW}========================================${NC}"
echo -e "${YELLOW}人事调转离模块 API 集成测试${NC}"
echo -e "${YELLOW}========================================${NC}"
echo ""
echo "基础URL: $BASE_URL"
echo "Token: ${TOKEN:0:20}..."
echo ""

echo -e "${YELLOW}1. 检查服务状态...${NC}"
HEALTH=$(http_request "GET" "/actuator/health" 2>/dev/null)
if echo "$HEALTH" | grep -q "UP\|status"; then
    echo -e "${GREEN}服务运行正常${NC}"
else
    echo -e "${YELLOW}注意: 无法获取服务状态，继续测试...${NC}"
fi
echo ""

# ================================================
# 入职申请测试
# ================================================
echo -e "${YELLOW}2. 入职申请测试${NC}"
echo "----------------------------------------"

# 创建入职申请
echo "测试: 创建入职申请..."
ENTRY_DATA='{
    "applicantName": "API测试员工",
    "gender": 1,
    "phone": "13900139001",
    "email": "api_test@example.com",
    "deptId": 1,
    "positionName": "软件工程师",
    "entryDate": "2026-04-15",
    "probationMonths": 3,
    "salary": "15000",
    "education": "本科",
    "school": "测试大学",
    "major": "计算机科学",
    "submitNow": false
}'

ENTRY_RESULT=$(http_request "POST" "/hr/entry" "$ENTRY_DATA")
ENTRY_ID=$(echo "$ENTRY_RESULT" | grep -o '"data":[0-9]*' | grep -o '[0-9]*' | head -1)

if [ -n "$ENTRY_ID" ] && [ "$ENTRY_ID" != "null" ]; then
    test_result "创建入职申请" "true" ""
else
    test_result "创建入职申请" "false" "Response: $ENTRY_RESULT"
fi

# 查询入职申请列表
echo "测试: 查询入职申请列表..."
ENTRY_LIST=$(http_request "GET" "/hr/entry/list?pageNum=1&pageSize=10")
if echo "$ENTRY_LIST" | grep -q "data\|records\|total"; then
    test_result "查询入职申请列表" "true" ""
else
    test_result "查询入职申请列表" "false" "Response: $ENTRY_LIST"
fi

# 查询入职申请详情
if [ -n "$ENTRY_ID" ]; then
    echo "测试: 查询入职申请详情..."
    ENTRY_DETAIL=$(http_request "GET" "/hr/entry/$ENTRY_ID")
    if echo "$ENTRY_DETAIL" | grep -q "applicantName\|data"; then
        test_result "查询入职申请详情" "true" ""
    else
        test_result "查询入职申请详情" "false" "Response: $ENTRY_DETAIL"
    fi
fi

echo ""

# ================================================
# 转正申请测试
# ================================================
echo -e "${YELLOW}3. 转正申请测试${NC}"
echo "----------------------------------------"

# 创建转正申请
echo "测试: 创建转正申请..."
REGULAR_DATA='{
    "regularDate": "2026-04-15",
    "workSummary": "试用期工作总结：完成了项目开发任务",
    "achievements": "主要成果：独立完成了用户模块开发",
    "selfEvaluation": "自我评价：工作认真负责",
    "improvements": "改进方向：需要加强沟通能力",
    "submitNow": false
}'

REGULAR_RESULT=$(http_request "POST" "/hr/regular" "$REGULAR_DATA")
REGULAR_ID=$(echo "$REGULAR_RESULT" | grep -o '"data":[0-9]*' | grep -o '[0-9]*' | head -1)

if [ -n "$REGULAR_ID" ] && [ "$REGULAR_ID" != "null" ]; then
    test_result "创建转正申请" "true" ""
else
    test_result "创建转正申请" "false" "Response: $REGULAR_RESULT"
fi

# 查询转正申请列表
echo "测试: 查询转正申请列表..."
REGULAR_LIST=$(http_request "GET" "/hr/regular/list?pageNum=1&pageSize=10")
if echo "$REGULAR_LIST" | grep -q "data\|records\|total"; then
    test_result "查询转正申请列表" "true" ""
else
    test_result "查询转正申请列表" "false" "Response: $REGULAR_LIST"
fi

echo ""

# ================================================
# 调动申请测试
# ================================================
echo -e "${YELLOW}4. 调动申请测试${NC}"
echo "----------------------------------------"

# 创建调动申请
echo "测试: 创建调动申请..."
TRANSFER_DATA='{
    "transferType": 1,
    "originalDeptId": 1,
    "originalPositionName": "软件工程师",
    "targetDeptId": 2,
    "targetPositionName": "高级软件工程师",
    "effectiveDate": "2026-04-15",
    "transferReason": "部门业务调整",
    "workHandover": "项目已交接完成",
    "originalSalary": "15000",
    "targetSalary": "20000",
    "submitNow": false
}'

TRANSFER_RESULT=$(http_request "POST" "/hr/transfer" "$TRANSFER_DATA")
TRANSFER_ID=$(echo "$TRANSFER_RESULT" | grep -o '"data":[0-9]*' | grep -o '[0-9]*' | head -1)

if [ -n "$TRANSFER_ID" ] && [ "$TRANSFER_ID" != "null" ]; then
    test_result "创建调动申请" "true" ""
else
    test_result "创建调动申请" "false" "Response: $TRANSFER_RESULT"
fi

# 查询调动申请列表
echo "测试: 查询调动申请列表..."
TRANSFER_LIST=$(http_request "GET" "/hr/transfer/list?pageNum=1&pageSize=10")
if echo "$TRANSFER_LIST" | grep -q "data\|records\|total"; then
    test_result "查询调动申请列表" "true" ""
else
    test_result "查询调动申请列表" "false" "Response: $TRANSFER_LIST"
fi

echo ""

# ================================================
# 离职申请测试
# ================================================
echo -e "${YELLOW}5. 离职申请测试${NC}"
echo "----------------------------------------"

# 创建离职申请
echo "测试: 创建离职申请..."
RESIGN_DATA='{
    "resignType": 1,
    "resignReason": "个人发展原因",
    "expectedLeaveDate": "2026-05-15",
    "workHandover": "工作交接说明",
    "handoverItems": [
        {
            "itemType": 1,
            "itemName": "项目交接",
            "itemContent": "完成项目A交接"
        },
        {
            "itemType": 2,
            "itemName": "文档交接",
            "itemContent": "技术文档已整理"
        }
    ],
    "submitNow": false
}'

RESIGN_RESULT=$(http_request "POST" "/hr/resign" "$RESIGN_DATA")
RESIGN_ID=$(echo "$RESIGN_RESULT" | grep -o '"data":[0-9]*' | grep -o '[0-9]*' | head -1)

if [ -n "$RESIGN_ID" ] && [ "$RESIGN_ID" != "null" ]; then
    test_result "创建离职申请" "true" ""
else
    test_result "创建离职申请" "false" "Response: $RESIGN_RESULT"
fi

# 查询离职申请列表
echo "测试: 查询离职申请列表..."
RESIGN_LIST=$(http_request "GET" "/hr/resign/list?pageNum=1&pageSize=10")
if echo "$RESIGN_LIST" | grep -q "data\|records\|total"; then
    test_result "查询离职申请列表" "true" ""
else
    test_result "查询离职申请列表" "false" "Response: $RESIGN_LIST"
fi

# 查询离职申请详情（包含交接清单）
if [ -n "$RESIGN_ID" ]; then
    echo "测试: 查询离职申请详情..."
    RESIGN_DETAIL=$(http_request "GET" "/hr/resign/$RESIGN_ID")
    if echo "$RESIGN_DETAIL" | grep -q "handoverItems\|resignReason"; then
        test_result "查询离职申请详情(含交接清单)" "true" ""
    else
        test_result "查询离职申请详情(含交接清单)" "false" "Response: $RESIGN_DETAIL"
    fi
fi

echo ""

# ================================================
# 清理测试数据
# ================================================
echo -e "${YELLOW}6. 清理测试数据${NC}"
echo "----------------------------------------"

if [ -n "$ENTRY_ID" ]; then
    echo "删除入职申请 ID: $ENTRY_ID"
    http_request "DELETE" "/hr/entry/$ENTRY_ID" > /dev/null
fi

if [ -n "$REGULAR_ID" ]; then
    echo "删除转正申请 ID: $REGULAR_ID"
    http_request "DELETE" "/hr/regular/$REGULAR_ID" > /dev/null
fi

if [ -n "$TRANSFER_ID" ]; then
    echo "删除调动申请 ID: $TRANSFER_ID"
    http_request "DELETE" "/hr/transfer/$TRANSFER_ID" > /dev/null
fi

if [ -n "$RESIGN_ID" ]; then
    echo "删除离职申请 ID: $RESIGN_ID"
    http_request "DELETE" "/hr/resign/$RESIGN_ID" > /dev/null
fi

echo -e "${GREEN}测试数据清理完成${NC}"
echo ""

# ================================================
# 测试结果汇总
# ================================================
echo -e "${YELLOW}========================================${NC}"
echo -e "${YELLOW}测试结果汇总${NC}"
echo -e "${YELLOW}========================================${NC}"
echo ""
echo -e "总测试数: $TOTAL_TESTS"
echo -e "${GREEN}通过: $PASSED_TESTS${NC}"
echo -e "${RED}失败: $FAILED_TESTS${NC}"
echo ""

if [ $FAILED_TESTS -eq 0 ]; then
    echo -e "${GREEN}所有测试通过!${NC}"
    exit 0
else
    echo -e "${RED}有测试失败，请检查日志${NC}"
    exit 1
fi
