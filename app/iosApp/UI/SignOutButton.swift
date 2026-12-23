import SwiftUI

/// 退出登录，点击后先确认
struct SignOutButton: View {
    let signOut: () async -> Void
    @State private var confirming = false
    @State private var running = false

    var body: some View {
        Button(role: .destructive) { confirming = true } label: {
            HStack {
                Text("auth.signOut").frame(maxWidth: .infinity, alignment: .leading)
                if running { ProgressView() }
            }
        }
        .disabled(running)
        .confirmationDialog("auth.signOut.confirm", isPresented: $confirming, titleVisibility: .visible) {
            Button("auth.signOut", role: .destructive) {
                Task {
                    running = true
                    await signOut()
                    running = false
                }
            }
        }
    }
}

#Preview {
    List { SignOutButton {} }
}
