#!/bin/bash
# 发票管理模块自动化测试脚本

BASE_URL="http://localhost:8080/api"
TOKEN=""

# 颜色定义
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# 测试计数器
PASS_COUNT=0
FAIL_COUNT=0

# 打印测试结果
print_result() {
    local test_name=$1
    local result=$2
    if [ $result -eq 0 ]; then
        echo -e "${GREEN}[PASS]${NC} $test_name"
        ((PASS_COUNT++))
    else
        echo -e "${RED}[FAIL]${NC} $test_name"
        ((FAIL_COUNT++))
    fi
}

# 打印分隔线
print_separator() {
    echo "============================================"
}

echo "发票管理模块自动化测试"
print_separator

# 1. 登录获取Token
echo -e "\n${YELLOW}1. 测试用户登录${NC}"
LOGIN_RESPONSE=$(curl -s -X POST "$BASE_URL/auth/login" \
    -H "Content-Type: application/json" \
    -d '{"username":"admin","password":"admin123"}')

TOKEN=$(echo $LOGIN_RESPONSE | grep -o '"token":"[^"]*"' | cut -d'"' -f4)

if [ -n "$TOKEN" ]; then
    print_result "用户登录" 0
    echo "Token: ${TOKEN:0:50}..."
else
    print_result "用户登录" 1
    echo "登录响应: $LOGIN_RESPONSE"
    exit 1
fi

# 2. 测试获取发票列表
echo -e "\n${YELLOW}2. 测试获取发票列表${NC}"
PAGE_RESPONSE=$(curl -s -X GET "$BASE_URL/invoice/page?pageNum=1&pageSize=10" \
    -H "Authorization: Bearer $TOKEN")

echo "响应: ${PAGE_RESPONSE:0:200}..."
if echo "$PAGE_RESPONSE" | grep -q '"code":200'; then
    print_result "获取发票列表" 0
else
    print_result "获取发票列表" 1
fi

# 3. 测试手动录入发票
echo -e "\n${YELLOW}3. 测试手动录入发票${NC}"
SAVE_RESPONSE=$(curl -s -X POST "$BASE_URL/invoice/save" \
    -H "Authorization: Bearer $TOKEN" \
    -H "Content-Type: application/json" \
    -d '{
        "invoiceNo": "TEST12345678",
        "invoiceCode": "1100201130",
        "invoiceType": 1,
        "invoiceTitle": "测试公司",
        "amount": 1000.00,
        "taxAmount": 130.00,
        "totalAmount": 1130.00,
        "invoiceDate": "2026-04-01",
        "sellerName": "销方公司",
        "sellerTaxNo": "91110000000000000X",
        "buyerName": "购方公司",
        "buyerTaxNo": "91110000000000001Y",
        "remark": "自动化测试发票"
    }')

echo "响应: $SAVE_RESPONSE"
INVOICE_ID=$(echo $SAVE_RESPONSE | grep -o '"id":[0-9]*' | head -1 | cut -d':' -f2)

if echo "$SAVE_RESPONSE" | grep -q '"code":200'; then
    print_result "手动录入发票" 0
    echo "发票ID: $INVOICE_ID"
else
    print_result "手动录入发票" 1
fi

# 4. 测试获取发票详情
echo -e "\n${YELLOW}4. 测试获取发票详情${NC}"
if [ -n "$INVOICE_ID" ] && [ "$INVOICE_ID" != "null" ]; then
    DETAIL_RESPONSE=$(curl -s -X GET "$BASE_URL/invoice/$INVOICE_ID" \
        -H "Authorization: Bearer $TOKEN")

    echo "响应: ${DETAIL_RESPONSE:0:200}..."
    if echo "$DETAIL_RESPONSE" | grep -q '"code":200'; then
        print_result "获取发票详情" 0
    else
        print_result "获取发票详情" 1
    fi
else
    print_result "获取发票详情" 1
    echo "跳过：没有有效的发票ID"
fi

# 5. 测试更新发票
echo -e "\n${YELLOW}5. 测试更新发票${NC}"
if [ -n "$INVOICE_ID" ] && [ "$INVOICE_ID" != "null" ]; then
    UPDATE_RESPONSE=$(curl -s -X PUT "$BASE_URL/invoice" \
        -H "Authorization: Bearer $TOKEN" \
        -H "Content-Type: application/json" \
        -d "{
            \"id\": $INVOICE_ID,
            \"invoiceNo\": \"TEST12345678\",
            \"invoiceCode\": \"1100201130\",
            \"invoiceType\": 1,
            \"invoiceTitle\": \"测试公司-已修改\",
            \"amount\": 2000.00,
            \"taxAmount\": 260.00,
            \"totalAmount\": 2260.00,
            \"invoiceDate\": \"2026-04-01\",
            \"sellerName\": \"销方公司-已修改\",
            \"sellerTaxNo\": \"91110000000000000X\",
            \"buyerName\": \"购方公司\",
            \"buyerTaxNo\": \"91110000000000001Y\",
            \"remark\": \"自动化测试发票-已修改\"
        }")

    echo "响应: ${UPDATE_RESPONSE:0:200}..."
    if echo "$UPDATE_RESPONSE" | grep -q '"code":200'; then
        print_result "更新发票" 0
    else
        print_result "更新发票" 1
    fi
else
    print_result "更新发票" 1
    echo "跳过：没有有效的发票ID"
fi

# 6. 测试搜索发票
echo -e "\n${YELLOW}6. 测试搜索发票${NC}"
SEARCH_RESPONSE=$(curl -s -X GET "$BASE_URL/invoice/page?invoiceNo=TEST12345678" \
    -H "Authorization: Bearer $TOKEN")

echo "响应: ${SEARCH_RESPONSE:0:200}..."
if echo "$SEARCH_RESPONSE" | grep -q '"code":200' && echo "$SEARCH_RESPONSE" | grep -q 'TEST12345678'; then
    print_result "搜索发票" 0
else
    print_result "搜索发票" 1
fi

# 7. 测试审核发票
echo -e "\n${YELLOW}7. 测试审核发票${NC}"
if [ -n "$INVOICE_ID" ] && [ "$INVOICE_ID" != "null" ]; then
    AUDIT_RESPONSE=$(curl -s -X POST "$BASE_URL/invoice/audit/$INVOICE_ID?status=1&auditRemark=自动化测试审核通过" \
        -H "Authorization: Bearer $TOKEN")

    echo "响应: ${AUDIT_RESPONSE:0:200}..."
    if echo "$AUDIT_RESPONSE" | grep -q '"code":200'; then
        print_result "审核发票" 0
    else
        print_result "审核发票" 1
    fi
else
    print_result "审核发票" 1
    echo "跳过：没有有效的发票ID"
fi

# 8. 测试录入第二张发票用于批量删除测试
echo -e "\n${YELLOW}8. 测试录入第二张发票${NC}"
SAVE2_RESPONSE=$(curl -s -X POST "$BASE_URL/invoice/save" \
    -H "Authorization: Bearer $TOKEN" \
    -H "Content-Type: application/json" \
    -d '{
        "invoiceNo": "TEST87654321",
        "invoiceCode": "1100201131",
        "invoiceType": 2,
        "invoiceTitle": "测试公司2",
        "amount": 500.00,
        "taxAmount": 65.00,
        "totalAmount": 565.00,
        "invoiceDate": "2026-04-01",
        "sellerName": "销方公司2",
        "buyerName": "购方公司2",
        "remark": "批量删除测试"
    }')

INVOICE_ID2=$(echo $SAVE2_RESPONSE | grep -o '"id":[0-9]*' | head -1 | cut -d':' -f2)

if echo "$SAVE2_RESPONSE" | grep -q '"code":200'; then
    print_result "录入第二张发票" 0
    echo "发票ID2: $INVOICE_ID2"
else
    print_result "录入第二张发票" 1
fi

# 9. 测试批量删除发票
echo -e "\n${YELLOW}9. 测试批量删除发票${NC}"
if [ -n "$INVOICE_ID2" ] && [ "$INVOICE_ID2" != "null" ]; then
    BATCH_DELETE_RESPONSE=$(curl -s -X DELETE "$BASE_URL/invoice/batch" \
        -H "Authorization: Bearer $TOKEN" \
        -H "Content-Type: application/json" \
        -d "[$INVOICE_ID2]")

    echo "响应: $BATCH_DELETE_RESPONSE"
    if echo "$BATCH_DELETE_RESPONSE" | grep -q '"code":200'; then
        print_result "批量删除发票" 0
    else
        print_result "批量删除发票" 1
    fi
else
    print_result "批量删除发票" 1
    echo "跳过：没有有效的发票ID"
fi

# 10. 测试导出发票
echo -e "\n${YELLOW}10. 测试导出发票Excel${NC}"
EXPORT_RESPONSE=$(curl -s -w "\nHTTP_CODE:%{http_code}" -X GET "$BASE_URL/invoice/export" \
    -H "Authorization: Bearer $TOKEN" \
    -o /tmp/invoice_export.xlsx)

HTTP_CODE=$(echo "$EXPORT_RESPONSE" | grep "HTTP_CODE" | cut -d':' -f2)
if [ "$HTTP_CODE" = "200" ]; then
    print_result "导出发票Excel" 0
    echo "文件已保存到 /tmp/invoice_export.xlsx"
else
    print_result "导出发票Excel" 1
fi

# 打印测试汇总
print_separator
echo -e "\n${YELLOW}测试汇总${NC}"
echo "通过: $PASS_COUNT"
echo "失败: $FAIL_COUNT"
echo "总计: $((PASS_COUNT + FAIL_COUNT))"
print_separator

if [ $FAIL_COUNT -eq 0 ]; then
    echo -e "${GREEN}所有测试通过！${NC}"
    exit 0
else
    echo -e "${RED}存在失败的测试用例${NC}"
    exit 1
fi
