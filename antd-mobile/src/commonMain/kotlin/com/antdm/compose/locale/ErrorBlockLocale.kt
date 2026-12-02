package com.antdm.compose.locale

import androidx.compose.runtime.Immutable
import com.antdm.compose.ErrorBlockStatus

@Immutable
data class ErrorBlockMessage(val title: String, val description: String)

@Immutable
data class ErrorBlockLocale(
    val default: ErrorBlockMessage,
    val disconnected: ErrorBlockMessage,
    val empty: ErrorBlockMessage,
    val busy: ErrorBlockMessage,
) {
    operator fun get(status: ErrorBlockStatus): ErrorBlockMessage = when (status) {
        ErrorBlockStatus.Default -> default
        ErrorBlockStatus.Disconnected -> disconnected
        ErrorBlockStatus.Empty -> empty
        ErrorBlockStatus.Busy -> busy
    }
}

internal val enUSErrorBlock = ErrorBlockLocale(
    default = ErrorBlockMessage("Oops, something went wrong", "Please wait a minute and try again"),
    disconnected = ErrorBlockMessage("Network is busy", "Try to refresh the page"),
    empty = ErrorBlockMessage("Hmm, couldn't find that...", "Want to try a new search?"),
    busy = ErrorBlockMessage("Oops, not loading", "Try to refresh the page"),
)

internal val zhCNErrorBlock = ErrorBlockLocale(
    default = ErrorBlockMessage("页面遇到一些小问题", "待会来试试"),
    disconnected = ErrorBlockMessage("网络有点忙", "动动手指帮忙修复"),
    empty = ErrorBlockMessage("没有找到你需要的东西", "找找其他的吧"),
    busy = ErrorBlockMessage("前方拥堵", "刷新试试"),
)

internal val zhTWErrorBlock = ErrorBlockLocale(
    default = ErrorBlockMessage("頁面遇到一些小問題", "待會來試試"),
    disconnected = ErrorBlockMessage("網路有點忙", "動動手指幫忙修復"),
    empty = ErrorBlockMessage("沒有找到您需要的東西", "找找其他的吧"),
    busy = ErrorBlockMessage("前方擁堵", "刷新試試"),
)

internal val zhHKErrorBlock = ErrorBlockLocale(
    default = ErrorBlockMessage("頁面遇到一些小問題", "待會來試試"),
    disconnected = ErrorBlockMessage("網絡有點忙", "動動手指幫忙修復"),
    empty = ErrorBlockMessage("沒有找到您需要的東西", "找找其他的吧"),
    busy = ErrorBlockMessage("前方擁堵", "刷新試試"),
)

internal val ruRUErrorBlock = ErrorBlockLocale(
    default = ErrorBlockMessage("Упс! Что-то пошло не так", "Пожалуйста, подождите минуту и повторите попытку"),
    disconnected = ErrorBlockMessage("Сеть занята", "Попробуйте обновить страницу"),
    empty = ErrorBlockMessage("Хм, не могу найти...", "Хотите попробовать другой запрос?"),
    busy = ErrorBlockMessage("Упс, не загружается", "Попробуйте обновить страницу"),
)

internal val esESErrorBlock = ErrorBlockLocale(
    default = ErrorBlockMessage("Oops, algo salió mal", "Por favor espere un minuto e intente nuevamente"),
    disconnected = ErrorBlockMessage("La red se encuentra ocupada", "Intente refrescar la página"),
    empty = ErrorBlockMessage("Hmm, no pudimos encontrar eso...", "Quieres intentar una nueva búsqueda?"),
    busy = ErrorBlockMessage("Oops, no está cargando", "Intente refrescar la página"),
)

internal val ptBRErrorBlock = ErrorBlockLocale(
    default = ErrorBlockMessage("Oops, algo deu errado", "Por favor, aguarde um minuto e tente novamente"),
    disconnected = ErrorBlockMessage("A rede está ocupada", "Tente atualizar a página"),
    empty = ErrorBlockMessage("Hmm, não conseguimos encontrar isso...", "Quer tentar uma nova busca?"),
    busy = ErrorBlockMessage("Oops, não está carregando", "Tente atualizar a página"),
)

internal val faIRErrorBlock = ErrorBlockLocale(
    default = ErrorBlockMessage("اوه، مشکلی پیش آمد", "لطفاً یک دقیقه صبر کنید و دوباره امتحان کنید"),
    disconnected = ErrorBlockMessage("شبکه مشغول است", "سعی کنید صفحه را به روز کنید"),
    empty = ErrorBlockMessage("هوم، نتونستم پیداش کنم...", "آیا می خواهید یک جستجوی جدید را امتحان کنید؟"),
    busy = ErrorBlockMessage("اوه، بارگیری نمی شود", "سعی کنید صفحه را به روز کنید"),
)

internal val koKRErrorBlock = ErrorBlockLocale(
    default = ErrorBlockMessage("문제가 발생했습니다", "잠시 후 다시 시도해주세요"),
    disconnected = ErrorBlockMessage("네트워크를 사용 중 입니다", "페이지를 새로고침 해주세요"),
    empty = ErrorBlockMessage("정보를 찾을 수 없습니다", "정확한 검색어인가요?"),
    busy = ErrorBlockMessage("로딩 되지 않았습니다.", "페이지를 새로고침 해주세요"),
)
