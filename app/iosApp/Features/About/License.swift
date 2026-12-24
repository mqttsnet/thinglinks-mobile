import Foundation

/// 安装包里用到的一个开源组件
struct License: Decodable, Hashable, Identifiable {
    let name: String
    let version: String
    let license: String
    let url: URL
    /// MIT 和 BSD 要求附上版权声明，其他协议没有
    let copyright: String?

    var id: String { name }
}

/// 开源许可的全部内容，由脚本从协议登记表生成
struct LicenseBook: Decodable {
    let components: [License]
    /// 协议名称 → 全文
    private let texts: [String: String]

    static let bundled = load(from: .main) ?? LicenseBook(components: [], texts: [:])

    static func load(from bundle: Bundle) -> LicenseBook? {
        guard let file = bundle.url(forResource: "licenses", withExtension: "json"), let data = try? Data(contentsOf: file) else { return nil }
        return try? JSONDecoder().decode(LicenseBook.self, from: data)
    }

    /// 协议全文，一段一项。原文按 80 列折行，在手机上会断成长短不齐的行，所以把同一段接起来
    func paragraphs(of license: License) -> [String] {
        (texts[license.license] ?? "").components(separatedBy: "\n\n").compactMap { paragraph in
            let text = paragraph.split(whereSeparator: \.isWhitespace).joined(separator: " ")
            return text.isEmpty ? nil : text
        }
    }
}
