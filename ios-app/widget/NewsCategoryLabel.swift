import SharedDomain

extension NewsCategory {
    var label: String {
        switch self {
        case .ukraine: return "Україна"
        case .england: return "Англія"
        case .spain: return "Іспанія"
        case .italy: return "Італія"
        case .germany: return "Німеччина"
        case .france: return "Франція"
        case .netherlands: return "Нідерланди"
        case .portugal: return "Португалія"
        case .poland: return "Польща"
        case .turkey: return "Туреччина"
        case .champions: return "Ліга Чемпіонів"
        case .other: return "Інше"
        }
    }
}
