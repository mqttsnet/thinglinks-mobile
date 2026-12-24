/** 手机有没有连上网络。连上了也不代表能访问服务端。返回停止监听的函数 */
export function watchNetwork(onChange: (online: boolean) => void) {
  const listener = ({ isConnected }: { isConnected: boolean }) => onChange(isConnected)
  uni.onNetworkStatusChange(listener)
  // 打开时就断网的，要先记下来，恢复时才知道有变化
  uni.getNetworkType({ success: ({ networkType }) => { if (networkType === 'none') onChange(false) } })
  return () => uni.offNetworkStatusChange(listener)
}
