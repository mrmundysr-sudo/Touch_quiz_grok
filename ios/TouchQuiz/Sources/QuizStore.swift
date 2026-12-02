import Foundation

@MainActor
class QuizStore: ObservableObject {
    @Published var projects: [StudyProject] = []
    @Published var folders: [StudyFolder] = []
    @Published var questions: [String: [StudyQuestion]] = [:] // projectId -> questions

    private let fileURL: URL = {
        let docs = FileManager.default.urls(for: .documentDirectory, in: .userDomainMask)[0]
        return docs.appendingPathComponent("touchquiz.json")
    }()

    init() { load() }

    func load() {
        guard let data = try? Data(contentsOf: fileURL),
              let decoded = try? JSONDecoder().decode(StoredData.self, from: data) else { return }
        projects = decoded.projects
        folders = decoded.folders
        questions = decoded.questions
    }

    func save() {
        let stored = StoredData(projects: projects, folders: folders, questions: questions)
        if let data = try? JSONEncoder().encode(stored) {
            try? data.write(to: fileURL)
        }
    }

    func addProject(title: String) {
        let p = StudyProject(title: title)
        projects.append(p)
        questions[p.id] = []
        save()
    }

    func addQuestion(to projectId: String, question: StudyQuestion) {
        var list = questions[projectId] ?? []
        var q = question
        q.projectId = projectId
        q.orderIndex = list.count
        list.append(q)
        questions[projectId] = list
        save()
    }

    func updateQuestion(_ q: StudyQuestion) {
        guard var list = questions[q.projectId], let idx = list.firstIndex(where: { $0.id == q.id }) else { return }
        list[idx] = q
        questions[q.projectId] = list
        save()
    }

    func export(project: StudyProject) -> String? {
        let qs = questions[project.id] ?? []
        let exp = ProjectExport(title: project.title, questions: qs.map { var c = $0; c.projectId = ""; return c })
        return try? JSONEncoder().encode(exp).base64EncodedString() // or pretty JSON
    }
}

struct StoredData: Codable {
    var projects: [StudyProject]
    var folders: [StudyFolder]
    var questions: [String: [StudyQuestion]]
}
