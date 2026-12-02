import Foundation

enum QuestionType: String, Codable, CaseIterable {
    case open = "OPEN"
    case singleChoice = "SINGLE_CHOICE"
    case multiChoice = "MULTI_CHOICE"
}

struct StudyQuestion: Identifiable, Codable, Hashable {
    var id: String = UUID().uuidString
    var projectId: String
    var questionText: String = ""
    var answerText: String = ""
    var choices: [String] = []
    var correctIndices: [Int] = []
    var explanation: String = ""
    var type: QuestionType = .open
    var included: Bool = true
    var orderIndex: Int = 0
}

struct StudyProject: Identifiable, Codable, Hashable {
    var id: String = UUID().uuidString
    var title: String = "Untitled Project"
    var folderId: String? = nil
    var createdAt: Date = Date()
    var updatedAt: Date = Date()
}

struct StudyFolder: Identifiable, Codable, Hashable {
    var id: String = UUID().uuidString
    var name: String = "New Folder"
    var parentId: String? = nil
}

struct StudyProgress: Codable {
    var questionId: String
    var correctCount: Int = 0
    var wrongCount: Int = 0
    var gotItCount: Int = 0
    var reviewAgainCount: Int = 0
    var lastStudied: Date = Date()
    var successPercent: Int {
        let total = correctCount + wrongCount
        return total == 0 ? 0 : correctCount * 100 / total
    }
}

struct ProjectExport: Codable {
    var title: String
    var questions: [StudyQuestion]
}
