import CoreImage.CIFilterBuiltins
import SwiftUI

/// 二维码。深色模式也是白底黑码，否则扫不出来
public struct TLQRCode: View {
    private let content: String
    private let label: String
    @State private var image: CGImage?

    /// - Parameter label: 读屏时说明这是什么二维码
    public init(_ content: String, label: String) {
        self.content = content
        self.label = label
    }

    public var body: some View {
        Color.white
            .overlay {
                if let image { Image(decorative: image, scale: 1).resizable().interpolation(.none) }
            }
            .aspectRatio(1, contentMode: .fit)
            .clipShape(.rect(cornerRadius: TLSize.radiusS, style: .continuous))
            .accessibilityElement()
            .accessibilityLabel(label)
            .accessibilityAddTraits(.isImage)
            .task(id: content) { image = Self.render(content) }
    }

    /// 一个像素对应一格，由界面放大
    private static func render(_ content: String) -> CGImage? {
        let filter = CIFilter.qrCodeGenerator()
        filter.message = Data(content.utf8)
        filter.correctionLevel = "M"
        guard let code = filter.outputImage else { return nil }
        // 系统只留了 1 格空白，标准要求 4 格
        let area = code.extent.insetBy(dx: -3, dy: -3)
        return CIContext().createCGImage(code.composited(over: CIImage(color: .white).cropped(to: area)), from: area)
    }
}

#Preview {
    TLQRCode("https://example.com", label: "示例二维码")
        .frame(width: 200)
        .padding()
        .background(Color.surfacePage)
        .preferredColorScheme(.dark)
}
