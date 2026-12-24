import SwiftUI

/// 弹出页面的内容：标题、可以滚动的内容、固定在底部的操作。放进系统的 `.sheet` 里，显示和关闭由外面决定。
/// 下滑、点外面和点关闭都一样，有没保存的内容时先问
public struct TLSheet<Content: View, Footer: View>: View {
    private let title: String
    private let unsaved: Bool
    private let scrolls: Bool
    private let close: () -> Void
    private let content: Content
    private let footer: Footer
    @State private var asking = false

    /// - Parameters:
    ///   - unsaved: 有没保存的内容
    ///   - scrolls: 内容自己能滚动时传 false，例如系统列表
    public init(
        _ title: String,
        unsaved: Bool = false,
        scrolls: Bool = true,
        close: @escaping () -> Void,
        @ViewBuilder content: () -> Content,
        @ViewBuilder footer: () -> Footer = { EmptyView() }
    ) {
        self.title = title
        self.unsaved = unsaved
        self.scrolls = scrolls
        self.close = close
        self.content = content()
        self.footer = footer()
    }

    public var body: some View {
        NavigationStack {
            main
                .safeAreaInset(edge: .bottom, spacing: 0) {
                    if Footer.self != EmptyView.self {
                        footer
                            .padding(.horizontal, TLSize.space4)
                            .padding(.vertical, TLSize.space3)
                            .background(Color.surfacePage)
                    }
                }
                .background(Color.surfacePage)
                .navigationTitle(title)
                .navigationBarTitleDisplayMode(.inline)
                .toolbar {
                    ToolbarItem(placement: .cancellationAction) {
                        TLIconButton(.close, label: String(localized: "common.close", bundle: .strings), press: requestClose)
                    }
                }
        }
        .interactiveDismissDisabled(unsaved)
        .background { DismissAttempt(blocked: unsaved, attempted: requestClose) }
        .dialog(asking ? question : nil)
    }

    @ViewBuilder
    private var main: some View {
        if scrolls {
            ScrollView {
                VStack(spacing: TLSize.space3) { content }
                    .padding(.horizontal, TLSize.space4)
                    .padding(.vertical, TLSize.space3)
            }
            .scrollDismissesKeyboard(.interactively)
        } else {
            content
        }
    }

    private var question: TLDialog {
        TLDialog(
            String(localized: "open.discard", bundle: .strings),
            actions: [.init(String(localized: "common.leave", bundle: .strings), destructive: true) {
                asking = false
                close()
            }],
            cancel: .cancel { asking = false }
        )
    }

    private func requestClose() {
        if unsaved { asking = true } else { close() }
    }
}

/// SwiftUI 不会告诉我们“用户想下滑关闭但被拦住了”，这里从系统接住这次下滑
private struct DismissAttempt: UIViewControllerRepresentable {
    let blocked: Bool
    let attempted: () -> Void

    func makeUIViewController(context _: Context) -> Controller { Controller() }

    func updateUIViewController(_ controller: Controller, context _: Context) {
        controller.attempted = attempted
        controller.blocked = blocked
    }

    final class Controller: UIViewController, UIAdaptivePresentationControllerDelegate {
        var attempted: () -> Void = {}
        var blocked = false { didSet { connect() } }
        private weak var original: (any UIAdaptivePresentationControllerDelegate)?

        override func viewDidAppear(_ animated: Bool) {
            super.viewDidAppear(animated)
            connect()
        }

        /// 只在要拦住时接管，其他时候还给系统，它靠这个知道页面已经关掉
        private func connect() {
            var top: UIViewController = self
            while let parent = top.parent { top = parent }
            guard top.presentingViewController != nil, let presentation = top.presentationController else { return }
            if blocked, presentation.delegate !== self {
                original = presentation.delegate
                presentation.delegate = self
            } else if !blocked, presentation.delegate === self {
                presentation.delegate = original
            }
        }

        func presentationControllerShouldDismiss(_: UIPresentationController) -> Bool { false }
        func presentationControllerDidAttemptToDismiss(_: UIPresentationController) { attempted() }
    }
}

private struct Samples: View {
    @State private var shown = true
    @State private var name = "青禾示范园"

    var body: some View {
        TLButton("修改空间") { shown = true }
            .frame(maxWidth: .infinity, maxHeight: .infinity)
            .background(Color.surfacePage)
            .sheet(isPresented: $shown) {
                TLSheet("修改空间", unsaved: name != "青禾示范园", close: { shown = false }) {
                    TLTextField("空间名称", text: $name)
                } footer: {
                    TLButton("保存", fullWidth: true) { shown = false }
                }
            }
    }
}

#Preview("浅色") { Samples() }
#Preview("深色") { Samples().preferredColorScheme(.dark) }
#Preview("最大字号") { Samples().dynamicTypeSize(.accessibility5) }
