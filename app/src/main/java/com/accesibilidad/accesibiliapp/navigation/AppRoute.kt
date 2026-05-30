package com.accesibilidad.accesibiliapp.navigation

sealed class AppRoute(val route: String) {
    object ProjectList : AppRoute("projectList")
    object HeuristicMenu : AppRoute("heuristicMenu")

    object WebPreviewRecording : AppRoute("webPreviewRecording?projectId={projectId}") {
        fun createRoute(projectId: Long): String {
            return "webPreviewRecording?projectId=$projectId"
        }
    }

    object WebPreviewCuration : AppRoute("webPreviewCuration?projectId={projectId}") {
        fun createRoute(projectId: Long): String {
            return "webPreviewCuration?projectId=$projectId"
        }
    }

    object WebPreview : AppRoute("webPreview?projectId={projectId}") {
        fun createRoute(projectId: Long): String {
            return "webPreview?projectId=$projectId"
        }
    }

    object Web3DPreview : AppRoute("web3DPreview?projectId={projectId}&unifiedReportId={unifiedReportId}") {
        fun createRoute(projectId: Long, unifiedReportId: Long? = null): String {
            val base = "web3DPreview?projectId=$projectId"
            return if (unifiedReportId != null) {
                "$base&unifiedReportId=$unifiedReportId"
            } else {
                base
            }
        }
    }

    object GraphEvaluation : AppRoute("graphEvaluation/{projectId}") {
        fun createRoute(projectId: Long): String {
            return "graphEvaluation/$projectId"
        }
    }

    object ReportDetail : AppRoute("reports/{reportId}") {
        fun createRoute(reportId: Long): String {
            return "reports/$reportId"
        }
    }
}
