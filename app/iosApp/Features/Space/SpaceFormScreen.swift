import DesignSystem
@preconcurrency import Shared
import SwiftUI

/// 创建和修改空间共用，弹出显示
struct SpaceFormScreen: View {
    @Environment(AppModel.self) private var app
    @Environment(\.dismiss) private var dismiss
    @State private var model: SpaceFormModel
    private let title: LocalizedStringKey

    /// - Parameter space: 要修改的空间，nil 表示创建
    init(space: SpaceDetail?) {
        _model = State(initialValue: SpaceFormModel(space: space))
        title = space == nil ? "space.create.title" : "space.edit.title"
    }

    var body: some View {
        ScreenScaffold(title: title) {
            VStack(spacing: TLSize.space5) {
                TLTextField(String(localized: "space.form.name"), text: $model.name, error: model.nameError, maxLength: 50)
                TLTextField(String(localized: "space.form.address"), text: $model.address, maxLength: 500)
                TLTextField(String(localized: "space.form.remark"), text: $model.remark, maxLength: 500, multiline: true)
            }
        }
        .toolbar {
            ToolbarItem(placement: .confirmationAction) {
                if model.submit.running {
                    ProgressView()
                } else {
                    Button("common.save") {
                        Task { if await model.save(app.client) { dismiss() } }
                    }
                }
            }
        }
        .interactiveDismissDisabled(model.submit.running)
        .messageAlert(Bindable(model.submit).message)
    }
}

#Preview {
    SheetScaffold { SpaceFormScreen(space: nil) }.environment(AppModel())
}
