import DesignSystem
@preconcurrency import Shared
import SwiftUI

/// 把企业名下的设备放进空间，可以连续绑定多台
struct BindDevicesScreen: View {
    @Environment(AppModel.self) private var app
    @State private var model: BindDevicesModel
    @State private var keyword = ""
    @State private var attempt = 0

    init(space: String) {
        _model = State(initialValue: BindDevicesModel(space: space))
    }

    var body: some View {
        ScreenScaffold(title: "space.bind.title") {
            TLCard(tone: .tint) {
                Text("space.bind.hint")
                    .font(.subheadline)
                    .frame(maxWidth: .infinity, alignment: .leading)
                    .padding(TLSize.space4)
            }
            LoadStateView(model.devices, retry: { attempt += 1 }) { devices in
                if devices.isEmpty { TLStateView(.empty, title: String(localized: "space.bind.empty")) }
                LazyVStack(spacing: TLSize.space2) {
                    ForEach(devices, id: \.deviceIdentification, content: row)
                    if let more = model.more {
                        LoadStateView(more, style: .section, retry: { Task { await model.loadMore() } }) { _ in }
                            // 滚动到底部时出现。加载完一页还在屏幕里，或者刚绑定完，靠编号变化再次触发
                            .task(id: "\(devices.count)-\(model.binding ?? "")") { await model.loadMore() }
                    }
                }
            }
        }
        .searchable(text: $keyword, placement: .navigationBarDrawer(displayMode: .always), prompt: "space.bind.search")
        .task(id: "\(attempt)-\(keyword)") {
            // 等输入停下来再搜索
            if !keyword.isEmpty { try? await Task.sleep(for: .milliseconds(300)) }
            if !Task.isCancelled { await model.load(app.client, keyword: keyword) }
        }
        .spaceAlerts(model.space)
    }

    private func row(_ device: BindableDevice) -> some View {
        TLCard {
            AdaptiveStack(spacing: TLSize.space3) {
                IconBadge(device.isGateway ? .gateway : .chip)
                VStack(alignment: .leading, spacing: 2) {
                    Text(device.displayName)
                    Text(device.productName ?? device.deviceIdentification).font(.footnote).foregroundStyle(.labelSecondary)
                    ConnectionDot(status: device.connectStatus)
                }
                .frame(maxWidth: .infinity, alignment: .leading)
                .accessibilityElement(children: .combine)
                action(device)
            }
            .padding(.horizontal, TLSize.space4)
            .padding(.vertical, TLSize.space3)
        }
    }

    @ViewBuilder
    private func action(_ device: BindableDevice) -> some View {
        let id = device.deviceIdentification
        if model.bound.contains(id) {
            TLTag(String(localized: "space.bind.done"), tone: .ok)
        } else if model.binding == id {
            ProgressView().frame(minWidth: 44, minHeight: 44)
        } else {
            Button("space.bind.action") { Task { await model.bind(app.client, device: id) } }
                .buttonStyle(.chip)
                .disabled(model.binding != nil)
                .accessibilityLabel("space.bind.actionOf \(device.displayName)")
        }
    }
}
