import SwiftUI

/// 弹窗，用来确认和说明。样式和读屏焦点都用系统的
public struct TLDialog {
    public struct Action {
        let text: String
        let destructive: Bool
        let press: () -> Void

        /// - Parameter destructive: 删除、退出这类不能撤销的操作
        public init(_ text: String, destructive: Bool = false, press: @escaping () -> Void = {}) {
            self.text = text
            self.destructive = destructive
            self.press = press
        }

        public static func confirm(press: @escaping () -> Void = {}) -> Action {
            Action(String(localized: "common.confirm", bundle: .strings), press: press)
        }

        public static func cancel(press: @escaping () -> Void = {}) -> Action {
            Action(String(localized: "common.cancel", bundle: .strings), press: press)
        }
    }

    let title: String
    let message: String?
    let actions: [Action]
    let cancel: Action?

    /// - Parameter cancel: 传 nil 时没有取消，用来说明一件事
    public init(_ title: String, message: String? = nil, actions: [Action], cancel: Action? = .cancel()) {
        self.title = title
        self.message = message
        self.actions = actions
        self.cancel = cancel
    }
}

public extension View {
    /// 不为 nil 时显示。一直显示到外面改成 nil，所以每个操作都要自己改
    func dialog(_ dialog: TLDialog?) -> some View {
        background { DialogPresenter(dialog: dialog).accessibilityHidden(true) }
    }

    /// 页面里的确认，点了任何一个都会关掉
    func dialog<Item>(_ item: Binding<Item?>, content: (Item) -> TLDialog) -> some View {
        dialog(item.wrappedValue.map { content($0).closing { item.wrappedValue = nil } })
    }

    /// 同上，不需要知道是哪一项时用
    func dialog(_ isPresented: Binding<Bool>, content: () -> TLDialog) -> some View {
        dialog(isPresented.wrappedValue ? content().closing { isPresented.wrappedValue = false } : nil)
    }

    /// 只说明一件事，点“确定”后清空
    func dialog(message: Binding<String?>, confirm: @escaping () -> Void = {}) -> some View {
        dialog(message) { TLDialog($0, actions: [.confirm(press: confirm)], cancel: nil) }
    }
}

private extension TLDialog {
    /// 先关掉再执行，执行中可以再弹出下一个
    func closing(_ close: @escaping () -> Void) -> TLDialog {
        func wrap(_ action: Action) -> Action {
            Action(action.text, destructive: action.destructive) {
                close()
                action.press()
            }
        }
        return TLDialog(title, message: message, actions: actions.map(wrap), cancel: cancel.map(wrap))
    }

    var buttons: [Action] { actions + [cancel].compactMap { $0 } }

    func looksSame(as other: TLDialog) -> Bool {
        title == other.title && message == other.message && buttons.map(\.text) == other.buttons.map(\.text)
    }
}

/// 弹窗放在单独的窗口里。用 SwiftUI 的 `alert` 时，弹出动画没结束页面就重建，会被系统关掉；有弹出页面时也会被挡住
private struct DialogPresenter: UIViewRepresentable {
    let dialog: TLDialog?

    func makeUIView(context _: Context) -> Anchor { Anchor(frame: .zero) }

    func updateUIView(_ anchor: Anchor, context: Context) {
        anchor.style = context.environment.colorScheme == .dark ? .dark : .light
        anchor.dialog = dialog
    }

    static func dismantleUIView(_ anchor: Anchor, coordinator _: ()) { anchor.dialog = nil }

    /// 只用来知道自己在哪个场景里，以及页面还在不在
    final class Anchor: UIView {
        var style = UIUserInterfaceStyle.unspecified { didSet { shown?.window.overrideUserInterfaceStyle = style } }
        var dialog: TLDialog? { didSet { sync() } }
        private var shown: (dialog: TLDialog, window: UIWindow)?

        override func didMoveToWindow() {
            super.didMoveToWindow()
            sync()
        }

        private func sync() {
            let wanted = window == nil ? nil : dialog
            if let wanted, let shown, wanted.looksSame(as: shown.dialog) { return }
            hide()
            if let wanted, let scene = window?.windowScene { show(wanted, in: scene) }
        }

        private func show(_ dialog: TLDialog, in scene: UIWindowScene) {
            let alert = UIAlertController(title: dialog.title, message: dialog.message, preferredStyle: .alert)
            for (index, button) in dialog.buttons.enumerated() {
                let isCancel = dialog.cancel != nil && index == dialog.buttons.count - 1
                alert.addAction(UIAlertAction(title: button.text, style: isCancel ? .cancel : button.destructive ? .destructive : .default) { [weak self] _ in
                    self?.press(index)
                })
            }
            let window = UIWindow(windowScene: scene)
            window.windowLevel = .alert
            window.overrideUserInterfaceStyle = style
            window.accessibilityViewIsModal = true
            window.rootViewController = UIViewController()
            window.isHidden = false
            shown = (dialog, window)
            window.rootViewController?.present(alert, animated: true)
        }

        private func press(_ index: Int) {
            // 显示期间页面可能更新过，用最新的操作
            let button = (dialog ?? shown?.dialog)?.buttons[index]
            shown?.window.isHidden = true
            shown = nil
            button?.press()
        }

        private func hide() {
            guard let window = shown?.window else { return }
            shown = nil
            window.rootViewController?.dismiss(animated: true) { window.isHidden = true }
        }
    }
}

private struct Samples: View {
    @State private var deleting: String? = "一号温室"

    var body: some View {
        TLButton("删除房间", variant: .danger) { deleting = "一号温室" }
            .frame(maxWidth: .infinity, maxHeight: .infinity)
            .background(Color.surfacePage)
            .dialog($deleting) { name in
                TLDialog("删除“\(name)”？", message: "里面的设备会变成未分配", actions: [.init("删除", destructive: true)])
            }
    }
}

#Preview("浅色") { Samples() }
#Preview("深色") { Samples().preferredColorScheme(.dark) }
#Preview("最大字号") { Samples().dynamicTypeSize(.accessibility5) }
