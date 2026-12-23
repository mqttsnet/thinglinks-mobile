import SwiftUI

public struct TLCard<Content: View>: View {
    private let content: Content

    public init(@ViewBuilder content: () -> Content) {
        self.content = content()
    }

    public var body: some View {
        VStack(spacing: 0) { content }
            .frame(maxWidth: .infinity)
            .background(Color.surfaceCard)
            .clipShape(.rect(cornerRadius: TLSize.radiusL, style: .continuous))
    }
}

#Preview {
    TLCard { TLListRow("客厅", detail: "3 台设备") }
        .padding()
        .background(Color.surfacePage)
}
