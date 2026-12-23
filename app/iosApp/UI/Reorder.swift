import Foundation

/// 列表拖动后的顺序
enum Reorder {
    /// 系统给出的是“插到第几个前面”，按移动前的位置算。换成移动后排在第几个，从 0 开始
    static func index(from: Int, to offset: Int) -> Int { offset > from ? offset - 1 : offset }

    static func moving<Item>(_ items: [Item], from: Int, to index: Int) -> [Item] {
        var items = items
        items.insert(items.remove(at: from), at: index)
        return items
    }
}
