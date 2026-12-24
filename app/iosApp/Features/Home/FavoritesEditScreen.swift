import DesignSystem
@preconcurrency import Shared
import SwiftUI

/// 选择首页显示哪些设备，拖动调整顺序，整体保存。弹出显示
struct FavoritesEditScreen: View {
    let space: String

    @Environment(AppModel.self) private var app
    @Environment(Navigator.self) private var navigator
    @Environment(\.dismiss) private var dismiss
    @State private var all: LoadState<[SpaceDevice]> = .loading
    @State private var selected: [SpaceDevice] = []
    @State private var saved: [SpaceDevice] = []
    @State private var submit = SubmitState()
    private let limit = Int(SpaceRepository.companion.MAX_FAVORITES)

    var body: some View {
        FormSheet(title: "favorite.edit.title", changed: changed, running: submit.running, scrolls: false, ready: isLoaded, save: save) {
            list
                // 一直显示拖动手柄和移除
                .environment(\.editMode, .constant(.active))
                .disabled(submit.running)
        }
        .task { await load() }
        .dialog(message: $submit.message)
    }

    private var list: some View {
        ListScaffold {
            LoadStateView(all, retry: { Task { await load() } }) { all in
                Section {
                    if selected.isEmpty { Text("home.favorites.empty").foregroundStyle(Color.textSecondary) }
                    ForEach(selected, id: \.deviceIdentification) { row($0) }
                        .onMove { selected.move(fromOffsets: $0, toOffset: $1) }
                        .onDelete { selected.remove(atOffsets: $0) }
                } header: {
                    header("favorite.edit.selected")
                }
                let chosen = Set(selected.map(\.deviceIdentification))
                let others = all.filter { !chosen.contains($0.deviceIdentification) }
                if !others.isEmpty {
                    Section {
                        ForEach(others, id: \.otherId) { device in
                            Button { add(device) } label: {
                                HStack {
                                    row(device).frame(maxWidth: .infinity, alignment: .leading)
                                    TLIcon.plus.image.resizable().frame(width: 20, height: 20).foregroundStyle(Color.brand)
                                        .accessibilityLabel("favorite.add")
                                }
                                .contentShape(.rect)
                            }
                            .buttonStyle(.borderless)
                        }
                    } header: {
                        header("favorite.edit.others")
                    }
                }
            }
        }
    }

    /// 系统默认的标题颜色在页面背景上看不清
    private func header(_ title: LocalizedStringKey) -> some View {
        Text(title).foregroundStyle(Color.textSecondary)
    }

    private var isLoaded: Bool {
        if case .loaded = all { true } else { false }
    }

    private var changed: Bool { selected.map(\.deviceIdentification) != saved.map(\.deviceIdentification) }

    private func row(_ device: SpaceDevice) -> some View {
        HStack(spacing: TLSize.space3) {
            IconBadge(device.isGateway ? .gateway : .chip)
            VStack(alignment: .leading, spacing: 2) {
                Text(device.displayName).foregroundStyle(Color.textPrimary)
                ConnectionDot(status: device.connectStatus)
            }
        }
        .accessibilityElement(children: .combine)
    }

    private func add(_ device: SpaceDevice) {
        guard selected.count < limit else {
            submit.message = String(localized: "favorite.edit.limit \(limit)")
            return
        }
        withAnimation { selected.append(device) }
    }

    private func save() {
        Task {
            let done = await submit.run {
                try await app.client.spaces.saveFavorites(id: space, devices: selected.map(\.deviceIdentification))
            }
            guard done else { return }
            navigator.toast = String(localized: "common.saved")
            dismiss()
        }
    }

    private func load() async {
        all.restart()
        let state = await LoadState.result {
            let devices = try await app.client.spaces.detail(id: space).devices
            saved = try await app.client.spaces.favorites(id: space)
            selected = saved
            return devices
        }
        if let state { all = state }
    }
}

private extension SpaceDevice {
    /// 和“首页显示”里的编号不同。编号相同时系统会把这一行移过去，不显示移除和拖动手柄
    var otherId: String { "other-\(deviceIdentification)" }
}
