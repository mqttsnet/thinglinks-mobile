import DesignSystem
@preconcurrency import Shared
import SwiftUI

/// 和具体页面无关的提示：打开目标时的询问和说明、版本更新提醒。根页面和弹出页面各放一份，只由最上层的显示
private struct AppPrompts: ViewModifier {
    let inSheet: Bool
    @Environment(AppModel.self) private var app
    @Environment(\.openURL) private var openURL

    func body(content: Content) -> some View {
        content
            .overlay {
                if active, app.opener.running {
                    ProgressView()
                        .padding(TLSize.space5)
                        .background(.regularMaterial, in: .rect(cornerRadius: TLSize.radiusM, style: .continuous))
                        .allowsHitTesting(false)
                }
            }
            .prompt(active && !app.entering ? prompt : nil)
            .onAppear { if inSheet { app.opener.covered = true } }
            .onDisappear { if inSheet { app.opener.covered = false } }
    }

    private var active: Bool { inSheet || !app.opener.covered }

    /// 同时有几个时一个一个来
    private var prompt: Prompt? {
        let opener = app.opener
        if let question = opener.question {
            return Prompt(title: question.title, detail: question.detail, choices: [
                .init("common.cancel", role: .cancel) { opener.cancel() },
                .init(question.action) { opener.accept() },
            ])
        }
        if let message = opener.message {
            return Prompt(title: message, choices: [.init("common.confirm") { opener.message = nil }])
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
    /// - Parameter inSheet: 放在弹出页面上
    func appPrompts(inSheet: Bool = false) -> some View { modifier(AppPrompts(inSheet: inSheet)) }

    /// 表单页用，内容改过还没保存时，切换企业或打开其他页面前会先问用户
    func unsaved(_ changed: Bool) -> some View { modifier(Unsaved(changed: changed)) }
}
