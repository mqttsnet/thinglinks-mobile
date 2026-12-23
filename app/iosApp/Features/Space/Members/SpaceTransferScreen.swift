import DesignSystem
@preconcurrency import Shared
import SwiftUI

/// 选一位成员，把空间转让给他
struct SpaceTransferScreen: View {
    @Environment(AppModel.self) private var app
    @Environment(Navigator.self) private var navigator
    @Environment(\.dismiss) private var dismiss
    @State private var model: SpaceModel
    @State private var chosen: SpaceMember?

    init(space: String) {
        _model = State(initialValue: SpaceModel(id: space))
    }

    var body: some View {
        ScreenScaffold(title: "space.transfer.title") {
            LoadStateView(model.detail, retry: { Task { await load() } }) { space in
                let others = space.members.filter { $0.userId != model.userId }
                if others.isEmpty {
                    TLStateView(.empty, title: String(localized: "space.transfer.empty"))
                } else {
                    TLCard { ForEach(others, id: \.userId, content: row) }
                }
            }
        }
        .disabled(model.submit.running)
        .reloads(load)
        .alert(
            chosen.map { String(localized: "space.transfer.confirm \($0.displayName)") } ?? "",
            isPresented: Binding { chosen != nil } set: { if !$0 { chosen = nil } },
            presenting: chosen
        ) { member in
            Button("common.cancel", role: .cancel) {}
            Button("space.transfer.action", role: .destructive) { transfer(to: member) }
        }
        .spaceAlerts(model)
    }

    private func row(_ member: SpaceMember) -> some View {
        Button { chosen = member } label: {
            MemberRow(name: member.displayName, role: member.role) {}.contentShape(.rect)
        }
        .buttonStyle(.plain)
    }

    private func transfer(to member: SpaceMember) {
        Task {
            guard await model.perform(app.client, { try await app.client.spaces.transfer(id: model.id, userId: member.userId) }) else { return }
            navigator.toast = String(localized: "space.transfer.done")
            dismiss()
        }
    }

    private func load() async {
        await model.load(app.client, withUser: true)
    }
}
