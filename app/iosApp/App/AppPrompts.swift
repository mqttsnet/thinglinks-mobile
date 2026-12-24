import DesignSystem
@preconcurrency import Shared
import SwiftUI

/// 和具体页面无关的提示：打开目标时的询问和说明、版本更新提醒。放在根页面
private struct AppPrompts: ViewModifier {
    @Environment(AppModel.self) private var app
    @Environment(\.openURL) private var openURL

    func body(content: Content) -> some View {
        content
            .overlay {
                if app.opener.running {
                    ProgressView()
                        .padding(TLSize.space5)
                        .background(.regularMaterial, in: .rect(cornerRadius: TLSize.radiusM, style: .continuous))
                        .allowsHitTesting(false)
                }
            }
            .dialog(dialog)
    }

    /// 同时有几个时一个一个来
    private var dialog: TLDialog? {
        let opener = app.opener
        if let question = opener.question {
            return TLDialog(question.title, message: question.detail, actions: [
                .init(String(localized: question.action), destructive: question.destructive) { opener.accept() },
            ], cancel: .cancel { opener.cancel() })
        }
        if let message = opener.message {
            return TLDialog(message, actions: [.confirm { opener.message = nil }], cancel: nil)
        }
        return app.updates.optional.map { policy in
            .update(policy) {
                openURL(app.updates.address)
                app.updates.later()
            } later: {
                app.updates.later()
            } skip: {
                app.updates.skip()
            }
        }
    }
}

private struct Unsaved: ViewModifier {
    let changed: Bool
    @Environment(AppModel.self) private var app

    func body(content: Content) -> some View {
        content
            .onChange(of: changed, initial: true) { app.opener.unsaved = changed }
            .onDisappear { app.opener.unsaved = false }
    }
}

extension View {
    func appPrompts() -> some View { modifier(AppPrompts()) }

    /// 表单页用，内容改过还没保存时，切换企业或打开其他页面前会先问用户
    func unsaved(_ changed: Bool) -> some View { modifier(Unsaved(changed: changed)) }
}
