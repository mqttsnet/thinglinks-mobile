import DesignSystem
@preconcurrency import Shared
import SwiftUI

/// 首页的常用设备，加载失败时只在这一块显示重试
struct HomeFavorites: View {
    let state: LoadState<[SpaceDevice]>
    let retry: () -> Void
    let edit: () -> Void
    let open: (SpaceDevice) -> Void

    var body: some View {
        SectionHeader("home.favorites.title") {
            if case let .loaded(devices) = state, !devices.isEmpty {
                Button(action: edit) { Text("common.edit").frame(minWidth: 44, minHeight: 44).contentShape(.rect) }
            }
        }
        switch state {
        case .loading, .failed:
            TLCard { LoadStateView(state, style: .section, retry: retry) { _ in } }
        case let .loaded(devices):
            if devices.isEmpty { empty } else {
                TileGrid {
                    ForEach(devices, id: \.deviceIdentification) { device in
                        DeviceTile(name: device.displayName, status: device.connectStatus, isGateway: device.isGateway) { open(device) }
                    }
                }
            }
        }
    }

    private var empty: some View {
        TLCard(tone: .tint) {
            VStack(spacing: TLSize.space3) {
                TLIcon.star.image.resizable().frame(width: 28, height: 28).foregroundStyle(.labelBrand).accessibilityHidden(true)
                Text("home.favorites.empty").font(.subheadline).multilineTextAlignment(.center)
                TLButton(String(localized: "home.favorites.choose"), press: edit)
            }
            .padding(TLSize.space5)
        }
    }
}
