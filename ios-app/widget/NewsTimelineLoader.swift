import Foundation
@preconcurrency import SharedDomain
import UIKit

@MainActor
enum NewsTimelineLoader {

    static func load() async -> NewsTimelinePlan {
        let graph = SharedGraph.shared
        var news = await readNews(graph)
        if NewsTimeline.needsRefresh(fetchedAt: news.fetchedAt, now: Date()) {
            await refresh(graph)
            news = await readNews(graph)
        }
        let plan = NewsTimeline.plan(stories: news.stories, fetchedAt: news.fetchedAt, now: Date())
        return await withImages(plan)
    }

    private static func withImages(_ plan: NewsTimelinePlan) async -> NewsTimelinePlan {
        let urls = plan.entries.compactMap { entry -> URL? in
            guard case .story(let story, _) = entry.content else { return nil }
            return story.imageURL
        }
        guard !urls.isEmpty else { return plan }
        let images = await NewsImageLoader.load(urls)
        let entries = plan.entries.map { entry -> NewsEntry in
            guard case .story(let story, _) = entry.content, let url = story.imageURL else { return entry }
            return NewsEntry(date: entry.date, content: entry.content, image: images[url])
        }
        return NewsTimelinePlan(entries: entries, reloadAt: plan.reloadAt)
    }

    private static func refresh(_ graph: SharedGraph) async {
        if let result = try? await graph.refreshDataUseCase.execute(),
           case .error(let failure) = onEnum(of: result) {
            NSLog("News Refresh failed: %@", "\(failure.e)")
        }
    }

    private static func readNews(_ graph: SharedGraph) async -> (stories: [NewsStory], fetchedAt: Date?) {
        guard let snapshot = try? await graph.newsRepository.getNews() else {
            return ([], nil)
        }
        let stories = snapshot.items
            .compactMap { $0 as? NewsItem }
            .map {
                NewsStory(link: $0.link,
                          title: $0.title,
                          category: $0.category?.label,
                          imageURL: URL(string: $0.imageUrl))
            }
        let fetchedAt = snapshot.fetchedAt.map {
            Date(timeIntervalSince1970: TimeInterval($0.toEpochMilliseconds()) / 1000)
        }
        return (stories, fetchedAt)
    }
}
