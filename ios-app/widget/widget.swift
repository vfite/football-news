import WidgetKit
import SwiftUI

struct NewsProvider: TimelineProvider {
    private static var sample: NewsEntry {
        NewsEntry(date: Date(),
                  content: .story(NewsStory(link: "", title: "Latest football news appears here", category: "Україна"), fetchedAt: Date()))
    }

    func placeholder(in context: Context) -> NewsEntry {
        Self.sample
    }

    func getSnapshot(in context: Context, completion: @escaping (NewsEntry) -> ()) {
        completion(Self.sample)
    }

    func getTimeline(in context: Context, completion: @escaping @Sendable (Timeline<NewsEntry>) -> ()) {
        Task { @MainActor in
            let plan = await NewsTimelineLoader.load()
            completion(Timeline(entries: plan.entries, policy: .after(plan.reloadAt)))
        }
    }
}

struct NewsWidgetEntryView : View {
    var entry: NewsProvider.Entry
    @Environment(\.widgetFamily) private var family

    var body: some View {
        ZStack {
            switch entry.content {
            case .story(let story, let fetchedAt):
                if family == .systemSmall {
                    SmallStoryView(category: story.category, title: story.title, image: entry.image)
                } else {
                    MediumStoryView(category: story.category, title: story.title, fetchedAt: fetchedAt, image: entry.image)
                }
            case .noNews:
                Text("No news yet")
                    .font(.system(size: 14))
                    .foregroundColor(.white)
            }
        }
        .frame(maxWidth: .infinity, maxHeight: .infinity)
        .containerBackground(Color("WidgetBackground"), for: .widget)
    }
}

private struct MediumStoryView: View {
    let category: String?
    let title: String
    let fetchedAt: Date
    let image: UIImage?

    var body: some View {
        HStack(spacing: 12) {
            NewsImageView(image: image)
                .frame(width: 120)
                .clipShape(RoundedRectangle(cornerRadius: 10, style: .continuous))
            VStack(alignment: .leading, spacing: 4) {
                if let category = category {
                    CategoryLabel(text: category)
                }
                Text(title)
                    .font(.subheadline.weight(.semibold))
                    .foregroundColor(.white)
                    .lineLimit(category == nil ? 5 : 4)
                Spacer(minLength: 0)
                Text(NewsTimeline.updatedLabel(fetchedAt: fetchedAt))
                    .font(.caption2)
                    .foregroundColor(.white.opacity(0.7))
            }
            .frame(maxWidth: .infinity, alignment: .leading)
        }
        .padding(12)
    }
}

private struct SmallStoryView: View {
    let category: String?
    let title: String
    let image: UIImage?

    var body: some View {
        ZStack(alignment: .bottomLeading) {
            NewsImageView(image: image)
            LinearGradient(colors: [.clear, .black.opacity(0.75)], startPoint: .center, endPoint: .bottom)
            VStack(alignment: .leading, spacing: 2) {
                if let category = category {
                    CategoryLabel(text: category)
                }
                Text(title)
                    .font(.caption.weight(.semibold))
                    .foregroundColor(.white)
                    .lineLimit(category == nil ? 4 : 3)
            }
            .padding(10)
        }
    }
}

private struct CategoryLabel: View {
    let text: String

    var body: some View {
        Text(text)
            .font(.caption2.weight(.bold))
            .foregroundColor(.white.opacity(0.85))
            .lineLimit(1)
    }
}

private struct NewsImageView: View {
    let image: UIImage?

    var body: some View {
        if let image = image {
            Color.clear.overlay(
                Image(uiImage: image)
                    .resizable()
                    .aspectRatio(contentMode: .fill)
            )
            .clipped()
        } else {
            ZStack {
                Color.white.opacity(0.15)
                Image(systemName: "sportscourt")
                    .font(.title2)
                    .foregroundColor(.white.opacity(0.7))
            }
        }
    }
}

struct NewsWidget: Widget {
    let kind: String = "NewsWidget"

    var body: some WidgetConfiguration {
        StaticConfiguration(kind: kind, provider: NewsProvider()) { entry in
            NewsWidgetEntryView(entry: entry)
        }
        .configurationDisplayName("Football News")
        .description("Latest football news.")
        .supportedFamilies([.systemSmall, .systemMedium])
        .contentMarginsDisabled()
    }
}

struct NewsWidget_Previews: PreviewProvider {
    private static let story = NewsEntry(
        date: Date(),
        content: .story(NewsStory(link: "", title: "Latest football news appears here", category: "Україна"), fetchedAt: Date()))

    static var previews: some View {
        Group {
            NewsWidgetEntryView(entry: story)
                .previewContext(WidgetPreviewContext(family: .systemMedium))
            NewsWidgetEntryView(entry: story)
                .previewContext(WidgetPreviewContext(family: .systemSmall))
            NewsWidgetEntryView(entry: NewsEntry(date: Date(), content: .noNews))
                .previewContext(WidgetPreviewContext(family: .systemMedium))
        }
    }
}
