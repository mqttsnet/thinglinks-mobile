import SwiftUI

/// 随时可能弹出的提示，例如收到链接、发现新版本。点了按钮才算看过。页面自己的提示用 `messageAlert`
struct Prompt {
    struct Choice: Identifiable {
        let title: LocalizedStringResource
        let role: ButtonRole?
        let press: () -> Void

        init(_ title: LocalizedStringResource, role: ButtonRole? = nil, press: @escaping () -> Void) {
            self.title = title
            self.role = role
            self.press = press
        }

        var id: String { title.key }
    }

    let title: String
    var detail: String?
    let choices: [Choice]
}

extension View {
    func prompt(_ prompt: Prompt?) -> some View {
        alert(prompt?.title ?? "", isPresented: Binding { prompt != nil } set: { _ in }, presenting: prompt) { prompt in
            ForEach(prompt.choices) { choice in
                Button(role: choice.role, action: choice.press) { Text(choice.title) }
            }
        } message: { prompt in
            if let detail = prompt.detail { Text(detail) }
        }
    }
}

#Preview {
    Color.clear.prompt(Prompt(title: "当前内容还没有保存，要离开吗？", choices: [.init("common.cancel", role: .cancel) {}, .init("common.confirm") {}]))
}
