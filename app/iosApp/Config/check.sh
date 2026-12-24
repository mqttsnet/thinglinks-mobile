#!/bin/sh
# 配置不完整时停止构建，避免打出连不上服务的包
case "$TL_ENVIRONMENT" in
    dev) file=Dev.local.xcconfig ;;
    test) file=Test.local.xcconfig ;;
    prod) file=Prod.local.xcconfig ;;
    *) echo "error: TL_ENVIRONMENT 只能是 dev、test、prod，现在是“${TL_ENVIRONMENT}”"; exit 1 ;;
esac
failed=0

# 参数：键名、当前值、是不是必填
check_url() {
    case "$2" in
        '') [ "$3" = optional ] || fail "缺少 ${1}" ;;
        http: | https:) fail "${1} 只剩“${2}”，双斜杠在 xcconfig 里是注释，要写成 /\$()/" ;;
        https://?*) ;;
        http://?*) [ "$TL_ENVIRONMENT" != prod ] || fail "${1} 在生产环境只能用 https" ;;
        *) fail "${1} 不是网址：${2}" ;;
    esac
}

fail() {
    echo "error: ${1}。请写到 app/iosApp/Config/$file"
    failed=1
}

links=optional
[ "$TL_ENVIRONMENT" != prod ] || links=required
check_url TL_BASE_URL "$TL_BASE_URL" required
check_url TL_TERMS_URL "$TL_TERMS_URL" $links
check_url TL_PRIVACY_URL "$TL_PRIVACY_URL" $links
[ -n "$TL_POLICY_VERSION" ] || fail "缺少 TL_POLICY_VERSION"
case "$TL_PUSH_ENABLED" in
    YES | NO) ;;
    *) fail "TL_PUSH_ENABLED 只能是 YES 或 NO" ;;
esac
exit $failed
