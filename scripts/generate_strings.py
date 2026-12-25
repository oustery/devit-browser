#!/usr/bin/env python3
"""Generate Android resources from a single bilingual source (English is authoritative)."""
from pathlib import Path
import xml.etree.ElementTree as ET

base = Path(__file__).resolve().parents[1] / 'app/src/main/res'
source = '''
app_name|DevSurf|DevSurf
settings_title|Settings|Настройки
common_ok|OK|ОК
common_cancel|Cancel|Отмена
common_close|Close|Закрыть
common_save|Save|Сохранить
common_delete|Delete|Удалить
common_edit|Edit|Изменить
common_add|Add|Добавить
common_remove|Remove|Удалить
common_clear|Clear|Очистить
common_search|Search|Поиск
common_refresh|Refresh|Обновить
common_retry|Try again|Повторить
common_loading|Loading…|Загрузка…
common_empty|Nothing here yet|Пока ничего нет
common_done|Done|Готово
common_next|Next|Далее
common_back|Back|Назад
common_skip|Skip|Пропустить
common_yes|Yes|Да
common_no|No|Нет
common_copy|Copy|Копировать
common_share|Share|Поделиться
common_open|Open|Открыть
common_import|Import|Импортировать
common_export|Export|Экспортировать
common_download|Download|Скачать
common_update|Update|Обновить
common_enabled|Enabled|Включено
common_disabled|Disabled|Отключено
common_on|On|Вкл.
common_off|Off|Выкл.
common_reset|Reset|Сбросить
common_confirm|Confirm|Подтвердить
common_warning|Warning|Предупреждение
common_error|Error|Ошибка
common_name|Name|Название
common_url|URL|URL
common_value|Value|Значение
common_key|Key|Ключ
common_type|Type|Тип
common_status|Status|Статус
common_time|Time|Время
common_size|Size|Размер
common_file|File|Файл
common_folder|Folder|Папка
common_default|Default|По умолчанию
common_custom|Custom|Пользовательский
common_all|All|Все
common_none|None|Нет
common_unknown|Unknown|Неизвестно
common_unavailable|Unavailable|Недоступно
common_optional|Optional|Необязательно
common_required|Required|Обязательно
common_continue|Continue|Продолжить
common_details|Details|Подробности
common_more|More|Ещё
common_apply|Apply|Применить
common_preview|Preview|Предпросмотр
common_rename|Rename|Переименовать
common_select|Select|Выбрать
common_change|Change|Изменить
common_copied|Copied|Скопировано
common_saved|Saved|Сохранено
common_failed|Operation failed|Не удалось выполнить
common_not_available|Not available on this device|Недоступно на этом устройстве
common_permission_required|Permission required|Требуется разрешение
common_untitled|Untitled|Без названия
common_home|Home|Главная
common_new|New|Создать
common_now|now|сейчас
common_min|%1$d min|%1$d мин
common_hour|%1$d h|%1$d ч
common_day|%1$d d|%1$d д
common_count|%1$d items|Элементов: %1$d
common_percent|%1$d%%|%1$d%%
common_memory|RAM: %1$d%%|ОЗУ: %1$d%%
common_in_memory|%1$d/%2$d in memory|В памяти: %1$d/%2$d
common_overflow|99+|99+
common_placeholder|…|…
common_not_set|Not set|Не задано
common_list|List|Список
common_grid|Grid|Сетка
common_up|Move up|Вверх
common_down|Move down|Вниз
common_hide|Hide|Скрыть
common_show|Show|Показать
common_restore|Restore|Восстановить
common_filter|Filter|Фильтр
common_format|Format|Формат
common_help|Help|Помощь
common_language|Language|Язык
common_version|Version %1$s|Версия %1$s
common_title|Title|Заголовок
common_description|Description|Описание
common_options|Options|Параметры
common_progress|Working…|Выполняется…
common_success|Success|Успешно
common_cancelled|Cancelled|Отменено
common_unsupported|Not supported|Не поддерживается
common_reload|Reload|Перезагрузить
common_exit|Exit|Выход
common_reorder|Drag to reorder|Перетащите, чтобы изменить порядок
common_empty_name|Enter a name|Введите название
common_invalid_url|Enter a valid URL|Введите корректный URL
common_something_wrong|Something went wrong|Что-то пошло не так
common_system|System|Системный
common_light|Light|Светлая
common_dark|Dark|Тёмная
common_english|English|Английский
common_russian|Русский|Русский
common_no_results|No results|Нет результатов
common_send|Send|Отправить
common_pause|Pause|Пауза
common_resume|Resume|Продолжить
common_stop|Stop|Остановить
common_reopen|Reopen|Открыть снова
common_learn_more|Learn more|Подробнее
common_show_all|Show all|Показать все
common_hide_all|Hide all|Скрыть все
common_selected|Selected|Выбрано
common_not_selected|Not selected|Не выбрано
common_local|Local|Локально
common_remote|Remote|Удалённо
common_secure|Secure|Защищено
common_not_secure|Not secure|Не защищено
common_expired|Expired|Истёк срок
common_valid|Valid|Действителен
common_invalid|Invalid|Недействительно
common_date|Date|Дата
common_path|Path|Путь
common_origin|Origin|Источник
common_host|Host|Хост
common_domain|Domain|Домен
common_port|Port|Порт
common_scheme|Scheme|Схема
common_password|Password|Пароль
common_username|Username|Имя пользователя
common_token|Token|Токен
common_body|Body|Тело
common_headers|Headers|Заголовки
common_response|Response|Ответ
common_request|Request|Запрос
common_method|Method|Метод
common_query|Query|Запрос
common_text|Text|Текст
common_json|JSON|JSON
common_html|HTML|HTML
common_javascript|JavaScript|JavaScript
common_css|CSS|CSS
common_xml|XML|XML
common_binary|Binary|Двоичные данные
common_base64|Base64|Base64
common_code|Code|Код
common_message|Message|Сообщение
common_source|Source|Источник
common_target|Target|Цель
common_separator|:|:
common_files|Files|Файлы
common_open_file|Open file|Открыть файл
common_save_file|Save file|Сохранить файл
common_choose_folder|Choose folder|Выбрать папку
common_granted|Granted|Разрешено
common_denied|Denied|Запрещено
common_ask|Ask|Спрашивать
common_allow|Allow|Разрешить
common_deny|Deny|Запретить
common_always|Always|Всегда
common_never|Never|Никогда
common_remember|Remember for this site|Запомнить для этого сайта
common_no_permission|Permission not granted|Разрешение не предоставлено
common_open_settings|Open settings|Открыть настройки
common_close_tab|Close tab|Закрыть вкладку
common_new_tab|New tab|Новая вкладка
common_tab|Tab|Вкладка
common_tabs|Tabs|Вкладки
common_session|Session|Сессия
common_today|Today|Сегодня
common_yesterday|Yesterday|Вчера
common_minutes|Minutes|Минуты
common_seconds|Seconds|Секунды
common_bytes|bytes|байт
common_unknown_size|Unknown size|Размер неизвестен
common_truncated|Truncated|Обрезано
common_limited|Limited|Ограничено
common_from_cache|From Cache|Из кэша
common_cached|Cached|Кэшировано
common_metadata_only|Metadata only|Только метаданные
common_no_data|No data|Нет данных
common_enter|Enter|Ввести
common_browse|Browse|Обзор
common_start|Start|Начать
common_finish|Finish|Завершить
common_install|Install|Установить
common_uninstall|Uninstall|Удалить
common_reinstall|Reinstall|Переустановить
common_update_available|Update available|Доступно обновление
common_connection|Connection|Соединение
common_network|Network|Сеть
common_console|Console|Консоль
common_elements|Elements|Элементы
common_tools|Tools|Инструменты
common_storage|Storage|Хранилище
common_history|History|История
common_settings|Settings|Настройки
common_about|About|О приложении
common_information|Information|Информация
common_page|Page|Страница
common_browser|Browser|Браузер
common_privacy|Privacy|Конфиденциальность
common_security|Security|Безопасность
common_appearance|Appearance|Внешний вид
common_developer|Developer|Разработчик
common_data|Data|Данные
common_shortcuts|Shortcuts|Ярлыки
common_tab_closed|Tab closed|Вкладка закрыта
common_undo|Undo|Отменить
common_action_failed|Action failed|Действие не удалось
common_required_field|This field is required|Это поле обязательно
common_not_found|Not found|Не найдено
common_invalid_input|Invalid input|Некорректный ввод
common_offline|Offline|Нет сети
common_online|Online|В сети
common_feedback|Feedback|Обратная связь
common_contact|Contact|Связаться
common_documentation|Documentation|Документация
common_website|Website|Веб-сайт
common_github|GitHub|GitHub
common_email|Email|Электронная почта
common_license|License|Лицензия
common_open_source|Open source|Открытый исходный код
common_local_only|Everything stays on this device|Всё остаётся на устройстве
common_no_tracking|No tracking or analytics|Без отслеживания и аналитики
common_no_server|No server validation|Без серверной проверки
common_all_available|All features are available|Все функции доступны
common_no_items|No items|Нет элементов
common_item_count|%1$d item(s)|Элементов: %1$d
common_clear_all|Clear all|Очистить всё
common_select_all|Select all|Выбрать всё
common_deselect_all|Deselect all|Снять выделение
common_move|Move|Переместить
common_drag|Drag|Перетащить
common_toggle|Toggle|Переключить
common_expand|Expand|Развернуть
common_collapse|Collapse|Свернуть
common_expand_all|Expand all|Развернуть всё
common_collapse_all|Collapse all|Свернуть всё
common_match|Match|Совпадение
common_no_match|No match|Нет совпадений
common_matches|%1$d matches|Совпадений: %1$d
common_match_count|%1$d of %2$d|%1$d из %2$d
common_previous|Previous|Предыдущий
common_forward|Forward|Вперёд
common_first|First|Первый
common_last|Last|Последний
common_ascending|Ascending|По возрастанию
common_descending|Descending|По убыванию
common_sort|Sort|Сортировка
common_recent|Recent|Недавние
common_repeat|Repeat|Повторить
common_run|Run|Запустить
common_attach|Attach file|Прикрепить файл
common_paste|Paste|Вставить
common_clipboard|Clipboard|Буфер обмена
common_text_copied|Text copied|Текст скопирован
common_link_copied|Link copied|Ссылка скопирована
common_image_copied|Image link copied|Ссылка на изображение скопирована
common_undo_close|Undo close|Отменить закрытие
common_deleted|Deleted|Удалено
common_saved_as|Saved as %1$s|Сохранено как %1$s
common_saved_to|Saved to %1$s|Сохранено в %1$s
common_download_started|Download started|Загрузка началась
common_download_failed|Download failed|Не удалось скачать
common_permission_message|Grant permission to continue|Предоставьте разрешение, чтобы продолжить
common_location|Location|Местоположение
common_camera|Camera|Камера
common_microphone|Microphone|Микрофон
common_protected_media|Protected media|Защищённый контент
common_other|Other|Другое
common_not_supported|Not supported by this platform|Платформа не поддерживает
common_restarting|Restarting…|Перезапуск…
common_wait|Please wait|Подождите
common_dismiss|Dismiss|Закрыть
common_continue_anyway|Continue anyway|Всё равно продолжить
common_return|Return|Вернуться
common_exit_app|Exit DevSurf?|Выйти из DevSurf?
common_back_to_exit|Press back again to exit|Нажмите «Назад» ещё раз для выхода
common_low_memory|Low memory (%1$d%%). Freed %2$d tab(s)|Мало памяти (%1$d%%). Освобождено вкладок: %2$d
common_page_error|Couldn't load page|Не удалось загрузить страницу
common_page_error_hint|Pull to refresh or try again|Потяните для обновления или повторите
common_page_crashed|This page crashed|Страница аварийно завершилась
common_page_killed|This page was killed by the system|Система завершила эту страницу
common_reload_page|Reload page|Перезагрузить страницу
common_provider_missing|WebView provider unavailable|Провайдер WebView недоступен
common_provider_info|System WebView or Chrome supplies the browser engine. Update it, clear its cache or force-stop it, then try again. A reboot may help.|Движок браузера предоставляется System WebView или Chrome. Обновите его, очистите кэш или остановите принудительно, затем повторите. Может помочь перезагрузка.
common_clear_cache|Clear app cache|Очистить кэш приложения
common_provider_settings|Open provider settings|Открыть настройки провайдера
common_popup_blocked|Popup blocked|Всплывающее окно заблокировано
common_external_title|Open in another app?|Открыть в другом приложении?
common_external_message|This link will open outside DevSurf.|Эта ссылка откроется вне DevSurf.
common_before_unload|Leave this page?|Покинуть эту страницу?
common_leave|Leave|Покинуть
common_stay|Stay|Остаться
common_open_external|Open in external browser|Открыть во внешнем браузере
common_open_new_tab|Open in new tab|Открыть в новой вкладке
common_copy_link|Copy link|Копировать ссылку
common_copy_image_link|Copy image link|Копировать ссылку на изображение
common_copy_text|Copy text|Копировать текст
common_show_full_url|Show full URL|Показать полный URL
common_hide_full_url|Hide full URL|Скрыть полный URL
common_download_link|Download link|Скачать ссылку
common_download_image|Download image|Скачать изображение
common_save_image|Save image|Сохранить изображение
common_inspect|Inspect element|Исследовать элемент
common_link|Link|Ссылка
common_image|Image|Изображение
common_selection|Selection|Выделение
common_no_webview|System WebView is unavailable|System WebView недоступен
common_not_https|This page does not use HTTPS|Эта страница не использует HTTPS
common_certificate_unavailable|Certificate unavailable|Сертификат недоступен
common_warning_ignored|Security warning ignored|Предупреждение безопасности проигнорировано
common_ssl_expired|Certificate expired|Срок сертификата истёк
common_ssl_not_yet_valid|Certificate is not yet valid|Сертификат ещё не действителен
common_ssl_untrusted|Certificate authority is not trusted|Центр сертификации не доверен
common_ssl_id_mismatch|Hostname does not match|Имя хоста не совпадает
common_ssl_date_invalid|Certificate date is invalid|Некорректная дата сертификата
common_ssl_invalid|Certificate is invalid|Недействительный сертификат
common_ssl_unknown|Unknown certificate error|Неизвестная ошибка сертификата
common_hsts|HTTPS-only policies may prevent proceeding on some sites.|Политики HTTPS могут не позволить продолжить на некоторых сайтах.
common_safe_malware|Malware|Вредоносное ПО
common_safe_phishing|Phishing|Фишинг
common_safe_unwanted|Unwanted software|Нежелательное ПО
common_safe_billing|Billing fraud|Мошенничество с платежами
common_safe_unknown|Unknown threat|Неизвестная угроза
common_safe_title|This site may be unsafe|Этот сайт может быть небезопасен
common_safe_visit|Visit anyway|Всё равно перейти
common_go_back|Go back|Вернуться
common_ssl_title|Your connection is not private|Ваше соединение не защищено
common_ssl_proceed|Proceed anyway (unsafe)|Всё равно продолжить (небезопасно)
common_page_info|Page info|Информация о странице
common_certificate|Certificate|Сертификат
common_secure_valid|Secure (valid certificate)|Защищено (действительный сертификат)
common_user_agent|User-Agent|User-Agent
common_issued_to|Issued to|Кому выдан
common_issued_by|Issued by|Кем выдан
common_valid_from|Valid from|Действителен с
common_valid_until|Valid until|Действителен до
common_fingerprint|SHA-256 fingerprint|Отпечаток SHA-256
common_protocol|Protocol|Протокол
common_title_url|Title and URL|Заголовок и URL
common_desktop|Desktop site|Полная версия
common_cookies|Cookies|Файлы cookie
common_javascript|JavaScript|JavaScript
common_enabled_disabled|Enabled / disabled|Включено / отключено
common_site_permissions|Site permissions|Разрешения сайтов
common_permission_count|%1$d site permissions|Разрешений сайтов: %1$d
common_clear_permissions|Clear all permissions|Очистить все разрешения
common_permission_cleared|Site permissions cleared|Разрешения сайтов очищены
common_http_auth|HTTP authentication|HTTP-аутентификация
common_client_cert|Select a client certificate|Выберите клиентский сертификат
common_geolocation|Location access|Доступ к местоположению
common_no_client_cert|No client certificate selected|Клиентский сертификат не выбран
common_choose_client_cert|Choose certificate|Выбрать сертификат
common_permission_site|Allow %1$s for %2$s?|Разрешить %1$s для %2$s?
common_file_chooser|Choose a file|Выберите файл
common_media_play|Play|Воспроизвести
common_media_pause|Pause|Пауза
common_media_next|Next|Следующий
common_media_previous|Previous|Предыдущий
common_media_notification|DevSurf media playback|Воспроизведение DevSurf
common_media_channel|Media playback|Воспроизведение медиа
common_screenshot_saved|Screenshot saved|Снимок экрана сохранён
common_shortcut_created|Shortcut created|Ярлык создан
common_shortcut_unsupported|Launcher shortcuts are not supported|Ярлыки лаунчера не поддерживаются
common_print|Print|Печать
common_print_unavailable|Printing is unavailable|Печать недоступна
common_save_page|Save page|Сохранить страницу
common_save_screenshot|Save as screenshot|Сохранить снимок экрана
common_screenshot|Screenshot|Снимок экрана
common_downloads|Downloads|Загрузки
common_pictures|Pictures/DevSurf|Изображения/DevSurf
common_reload_clear|Reload & clear|Перезагрузить и очистить
common_site_data_cleared|Site data cleared|Данные сайта очищены
common_history_cleared|History cleared|История очищена
common_browsing_data_cleared|Browsing data cleared|Данные просмотра очищены
common_data_reset|All data reset|Все данные сброшены
common_cache_size|Cache size|Размер кэша
common_cache_size_value|%1$s used|Занято: %1$s
common_clear_history|Clear all history|Очистить всю историю
common_clear_browsing|Clear browsing data|Очистить данные просмотра
common_clear_all_data|Clear all data & reset|Очистить все данные и сбросить
common_clear_confirm|This cannot be undone.|Это действие нельзя отменить.
common_reset_explanation|Preferences, databases and files will be removed. The welcome wizard will appear again.|Настройки, базы данных и файлы будут удалены. Мастер приветствия появится снова.
common_clear_browsing_explanation|This clears the cache, cookies and WebView storage.|Будут очищены кэш, cookie и хранилище WebView.
common_clear_history_explanation|Page and search history will be deleted.|История страниц и поиска будет удалена.
common_no_email|No email app is configured|Почтовое приложение не настроено
common_share_diagnostics|Share diagnostics|Поделиться диагностикой
common_report_bug|Report a bug|Сообщить об ошибке
common_about_tagline|A mobile browser with built-in developer tools|Мобильный браузер со встроенными инструментами разработчика
common_about_oss|Open source • Apache-2.0|Открытый исходный код • Apache-2.0
common_about_repo|Repository URL is not configured|URL репозитория не настроен
common_about_contact|Choose an app to share diagnostics|Выберите приложение, чтобы отправить диагностику
menu_navigation|Navigation|Навигация
menu_back|Back|Назад
menu_forward|Forward|Вперёд
menu_refresh|Refresh|Обновить
menu_stop|Stop|Остановить
menu_info|Page info|Информация о странице
menu_desktop|Desktop site|Полная версия
menu_find|Find on page|Найти на странице
menu_eruda_on|Eruda ON|Eruda ВКЛ
menu_eruda_off|Eruda OFF|Eruda ВЫКЛ
menu_blocked|Blocked…|Заблокировано…
menu_block_element|Block element on site|Заблокировать элемент на сайте
menu_shortcuts|Customize shortcuts|Настроить ярлыки
menu_create_shortcut|Create shortcut|Создать ярлык
menu_print|Print|Печать
menu_screenshot|Save as screenshot|Сохранить снимок экрана
menu_share|Share|Поделиться
menu_download|Download|Скачать
menu_reload_clear|Reload & clear|Перезагрузить и очистить
menu_history|History|История
menu_settings|Settings|Настройки
menu_tools|Developer tools|Инструменты разработчика
menu_exit|Exit|Выход
menu_save|Save page|Сохранить страницу
menu_devtools|DevTools|DevTools
menu_shortcuts_edit|Edit shortcuts|Изменить ярлыки
menu_shortcuts_reset|Reset shortcuts|Сбросить ярлыки
menu_shortcuts_hidden|Hidden shortcuts|Скрытые ярлыки
menu_shortcuts_preview|Preview|Предпросмотр
menu_shortcuts_grid|Grid view|Сетка
menu_shortcuts_list|List view|Список
menu_shortcuts_drag|Drag to reorder; tap × to hide|Перетащите для порядка; нажмите ×, чтобы скрыть
menu_shortcuts_restored|Shortcut restored|Ярлык восстановлен
menu_shortcuts_reset_done|Shortcuts reset|Ярлыки сброшены
menu_open_url|Open URL|Открыть URL
menu_search_web|Search the web|Поиск в интернете
menu_address|Address|Адрес
menu_tabs|Tabs|Вкладки
menu_new_tab|New tab|Новая вкладка
menu_tab_switcher|Tab switcher|Переключатель вкладок
menu_tab_grid|Grid view|Сетка
menu_tab_list|List view|Список
menu_close_all|Close all tabs|Закрыть все вкладки
menu_tab_count|%1$d tabs|Вкладок: %1$d
menu_tab_untitled|…|…
menu_tab_home|Home|Главная
menu_history|History|История
history_title|History|История
history_empty|No browsing history|История просмотра пуста
history_clear|Clear history|Очистить историю
history_delete|Delete entry|Удалить запись
history_search|Search history|Поиск по истории
history_visit|Visit|Посещение
history_page|Page history|История страниц
history_search_queries|Search history|История поиска
history_relative_now|now|сейчас
history_relative_minutes|%1$d min ago|%1$d мин назад
history_relative_hours|%1$d h ago|%1$d ч назад
history_relative_days|%1$d d ago|%1$d д назад
suggestion_history|History|История
suggestion_search|Search|Поиск
suggestion_suggestion|Suggestion|Подсказка
suggestion_open_url|Open URL|Открыть URL
suggestion_search_for|Search for %1$s|Искать %1$s
suggestion_clear|Clear input|Очистить ввод
suggestion_placeholder|Search or enter URL|Поиск или ввод URL
suggestion_search_engine|Search engine|Поисковая система
suggestion_enter_url|Enter a URL or search term|Введите URL или поисковый запрос
suggestion_clipboard|Copied link|Ссылка скопирована
home_title|DevSurf Home|Главная DevSurf
home_search|Search the web|Поиск в интернете
home_search_short|Search…|Поиск…
home_pinned|Pinned sites|Закреплённые сайты
home_pin|Pin site|Закрепить сайт
home_unpin|Unpin site|Открепить сайт
home_remove_pin|Remove pin|Удалить закрепление
home_last_visits|Last visits|Последние посещения
home_tips|Quick tips|Быстрые советы
home_tip_terminal|Terminal → DevTools|Терминал → DevTools
home_tip_elements|Pick an element to inspect it|Выберите элемент для исследования
home_tip_injector|Injector auto-runs your scripts|Инжектор запускает скрипты автоматически
home_footer|Built for curious developers.|Создано для любознательных разработчиков.
home_tagline|Explore, inspect, browse.|Исследуйте, отслеживайте, просматривайте.
home_privacy|Everything stays on this device|Все данные остаются на устройстве
home_quick_console|Console|Консоль
home_quick_network|Network|Сеть
home_quick_elements|Elements|Элементы
home_quick_injector|Injector|Инжектор
home_history_all|All|Все
home_empty_history|Your recent visits will appear here|Здесь появятся последние посещения
home_engine|Search engine|Поисковая система
home_pinned_empty|Pin your favorite sites here|Закрепите любимые сайты здесь
home_open|Open|Открыть
home_add_pin|Add a pinned site|Добавить закреплённый сайт
wizard_title|Welcome to DevSurf|Добро пожаловать в DevSurf
wizard_welcome|Welcome|Добро пожаловать
wizard_setup|Setup|Настройка
wizard_done|Done|Готово
wizard_intro|A mobile browser with built-in developer tools.|Мобильный браузер со встроенными инструментами разработчика.
wizard_feature_console|Console: run JavaScript and inspect logs|Консоль: JavaScript и журналы
wizard_feature_network|Network: inspect requests and responses|Сеть: запросы и ответы
wizard_feature_elements|Elements: inspect and edit the page|Элементы: исследование и редактирование
wizard_feature_injector|Injector: run your own scripts|Инжектор: ваши собственные скрипты
wizard_start_page|Start page|Стартовая страница
wizard_home|DevSurf Home|Главная DevSurf
wizard_custom_url|Custom URL|Пользовательский URL
wizard_url_hint|Enter a complete https:// URL|Введите полный URL https://
wizard_defaults|The recommended defaults are selected.|Выбраны рекомендуемые настройки.
wizard_content_note|Page content comes from the sites you visit.|Содержимое страниц приходит с посещаемых сайтов.
wizard_change_anytime|You can change these anytime in Settings.|Вы можете изменить это в Настройках в любое время.
wizard_summary|Your setup|Ваши настройки
wizard_start_browsing|Start browsing|Начать просмотр
wizard_skip|Skip setup|Пропустить настройку
wizard_invalid_url|Enter a valid start page URL|Введите корректный URL стартовой страницы
coach_title|Your DevTools are here|Ваши DevTools здесь
coach_description|Tap the terminal icon to inspect the page.|Нажмите значок терминала, чтобы исследовать страницу.
coach_got_it|Got it|Понятно
coach_dismiss|Dismiss tip|Закрыть подсказку
page_title|Page info|Информация о странице
page_tab_page|Page|Страница
page_tab_certificate|Certificate|Сертификат
page_title_label|Title|Заголовок
page_url|URL|URL
page_host|Host|Хост
page_protocol|Protocol|Протокол
page_security|Security|Безопасность
page_javascript|JavaScript|JavaScript
page_cookies|Cookies|Файлы cookie
page_desktop|Desktop site|Полная версия
page_user_agent|User-Agent|User-Agent
page_copy_url|Copy URL|Копировать URL
page_certificate_issued_to|Issued to|Кому выдан
page_certificate_issued_by|Issued by|Кем выдан
page_certificate_valid_from|Valid from|Действителен с
page_certificate_valid_until|Valid until|Действителен до
page_certificate_fingerprint|SHA-256 fingerprint|Отпечаток SHA-256
page_certificate_expired|This certificate has expired|Срок этого сертификата истёк
page_certificate_unavailable|Certificate unavailable|Сертификат недоступен
page_certificate_not_https|Certificate information is available only for HTTPS|Информация о сертификате доступна только для HTTPS
page_warning_ignored|Warning ignored for this page|Предупреждение для страницы проигнорировано
page_secure_valid|Secure (valid certificate)|Защищено (действительный сертификат)
page_secure|Secure|Защищено
page_not_secure|Not secure|Не защищено
page_error_title|Couldn't load page|Не удалось загрузить страницу
page_error_hint|Pull to refresh or tap Try again|Потяните для обновления или нажмите «Повторить»
page_renderer_retry|Tap Try again to reopen this page.|Нажмите «Повторить», чтобы снова открыть страницу.
page_error_original|Original URL: %1$s|Исходный URL: %1$s
page_ssl_title|Your connection is not private|Ваше соединение не защищено
page_ssl_details|Certificate details|Подробности сертификата
page_ssl_proceed|Proceed anyway (unsafe)|Всё равно продолжить (небезопасно)
page_ssl_go_back|Go back|Вернуться
page_ssl_hsts|HSTS may prevent proceeding on some sites.|HSTS может запретить продолжение на некоторых сайтах.
page_safe_title|This site may be unsafe|Этот сайт может быть небезопасен
page_safe_visit|Visit anyway|Всё равно перейти
page_safe_back|Go back|Вернуться
page_render_crashed|The page renderer crashed|Процесс страницы аварийно завершился
page_render_killed|The page renderer was killed|Процесс страницы завершён системой
page_render_reload|Reload|Перезагрузить
page_render_close|Close tab|Закрыть вкладку
page_provider_title|WebView provider unavailable|Провайдер WebView недоступен
page_provider_message|System WebView or Chrome is required. Update it, clear its cache, force-stop it, or reboot.|Требуется System WebView или Chrome. Обновите его, очистите кэш, остановите или перезагрузите устройство.
page_provider_info|Provider info|Информация о провайдере
page_provider_clear|Clear app cache|Очистить кэш приложения
page_provider_settings|Open settings|Открыть настройки
page_external_title|Open in another app?|Открыть в другом приложении?
page_external_message|Open %1$s outside DevSurf?|Открыть %1$s вне DevSurf?
page_before_unload_title|Leave this page?|Покинуть эту страницу?
page_before_unload_message|Changes you made may not be saved.|Внесённые изменения могут быть не сохранены.
page_before_unload_leave|Leave|Покинуть
page_before_unload_stay|Stay|Остаться
page_auth_title|HTTP authentication|HTTP-аутентификация
page_auth_username|Username|Имя пользователя
page_auth_password|Password|Пароль
page_auth_login|Sign in|Войти
page_permission_title|Site permission|Разрешение сайта
page_permission_remember|Remember for this site|Запомнить для этого сайта
page_client_cert_title|Client certificate|Клиентский сертификат
page_client_cert_choose|Choose certificate|Выбрать сертификат
page_popup_blocked|Popup blocked|Всплывающее окно заблокировано
page_find_title|Find on page|Найти на странице
page_find_hint|Find in page…|Найти на странице…
page_find_previous|Previous match|Предыдущее совпадение
page_find_next|Next match|Следующее совпадение
page_find_clear|Clear find|Очистить поиск
page_find_no_matches|No matches|Нет совпадений
page_find_count|%1$d/%2$d|%1$d/%2$d
page_find_placeholder|0/0|0/0
page_loading|Loading…|Загрузка…
page_refresh_hint|Pull to refresh|Потяните для обновления
page_blocked|Blocked requests|Заблокированные запросы
page_blocked_count|Blocked: %1$d|Заблокировано: %1$d
save_title|Save page|Сохранить страницу
save_format|Format|Формат
save_name|File name|Имя файла
save_folder|Folder|Папка
save_default_downloads|Default Downloads|Загрузки по умолчанию
save_change_folder|Change folder|Изменить папку
save_visible|Visible area|Видимая область
save_full|Full page|Вся страница
save_js_full|JavaScript full-page tiling|Полная страница по фрагментам JavaScript
save_screenshot_preview|Screenshot preview|Предпросмотр снимка
save_png|PNG screenshot|Снимок PNG
save_pdf|PDF|PDF
save_mhtml|MHTML archive|Архив MHTML
save_html|HTML (as received)|HTML (как получен)
save_dom|DOM HTML|HTML DOM
save_zip|With files (ZIP)|С файлами (ZIP)
save_save_format|Save %1$s|Сохранить %1$s
save_size|Size: %1$s|Размер: %1$s
save_done|Saved to Downloads: %1$s|Сохранено в Загрузки: %1$s
save_failed|Could not save file|Не удалось сохранить файл
save_downloading_files|Downloading files %1$d/%2$d|Загрузка файлов %1$d/%2$d
save_preparing|Preparing…|Подготовка…
save_writing|Writing…|Запись…
save_untitled|untitled|без_названия
save_no_resources|No resources found|Ресурсы не найдены
save_partial|Partial file saved|Частичный файл сохранён
save_partial_action|Save partial file|Сохранить частичный файл
save_open_with|Open with another app|Открыть в другом приложении
save_copy_fragment|Copy current fragment|Копировать текущий фрагмент
save_file_missing|File was removed from cache; metadata is still available|Файл удалён из кэша; метаданные сохранены
save_preview|Preview|Предпросмотр
save_screenshot_failed|Could not capture screenshot|Не удалось сделать снимок
save_print|Print|Печать
save_archive_failed|Could not save archive|Не удалось сохранить архив
save_permission|Storage permission is needed for this folder|Для этой папки требуется разрешение хранилища
save_permission_legacy|Grant storage permission for downloads|Разрешите доступ к хранилищу для загрузок
save_file_chooser|Choose where to save|Выберите место сохранения
save_export|Export|Экспорт
save_export_failed|Export failed|Экспорт не удался
save_exported|Exported|Экспортировано
save_share|Share file|Поделиться файлом
save_share_failed|Could not share file|Не удалось поделиться файлом
save_name_hint|Name without extension|Имя без расширения
save_format_hint|Choose a format|Выберите формат
save_html_hint|HTML from the server if available, otherwise from the current DOM.|HTML с сервера, если доступен, иначе из текущего DOM.
settings_appearance|Appearance|Внешний вид
settings_search|Search|Поиск
settings_browser|Browser|Браузер
settings_privacy|Privacy & Security|Конфиденциальность и безопасность
settings_data|Data|Данные
settings_developer|Developer|Разработчик
settings_devtools|DevTools|DevTools
settings_about|About|О приложении
settings_theme|Theme|Тема
settings_theme_light|Light|Светлая
settings_theme_dark|Dark|Тёмная
settings_theme_system|System|Системная
settings_language|Language|Язык
settings_language_system|System|Системный
settings_blur|Blur overlays|Размытие оверлеев
settings_blur_hint|When off, overlays use a scrim.|Если выключено, используется затемнение.
settings_search_engine|Search engine|Поисковая система
settings_search_suggest|Search suggestions|Подсказки поиска
settings_pull_refresh|Pull to refresh|Потянуть для обновления
settings_overscroll|Overscroll effect|Эффект перепрокрутки
settings_desktop|Desktop site|Полная версия
settings_custom_ua|Custom User-Agent|Пользовательский User-Agent
settings_custom_ua_hint|Use a preset or build your own|Выберите шаблон или создайте свой
settings_custom_ua_presets|Presets|Шаблоны
settings_custom_ua_constructor|Constructor|Конструктор
settings_custom_ua_custom|Custom text|Произвольный текст
settings_custom_ua_preview|Preview|Предпросмотр
settings_custom_ua_delete_first|First delete Custom User-Agent|Сначала удалите пользовательский User-Agent
settings_custom_ua_desktop_first|First disable Desktop site|Сначала отключите полную версию
settings_start_page|Start page|Стартовая страница
settings_start_home|DevSurf Home|Главная DevSurf
settings_start_custom|Custom URL|Пользовательский URL
settings_start_custom_hint|Enter a complete https:// URL|Введите полный URL https://
settings_text_zoom|Text size|Размер текста
settings_text_zoom_sample|The quick brown fox jumps over the lazy dog.|Съешь ещё этих мягких французских булок.
settings_custom_headers|Custom headers|Пользовательские заголовки
settings_custom_headers_hint|Headers are added to proxied requests|Заголовки добавляются к проксируемым запросам
settings_item_webview|WebView settings|Настройки WebView
settings_javascript|JavaScript|JavaScript
settings_adblock|Ad blocking|Блокировка рекламы
settings_adblock_filters|AdBlock filters|Фильтры блокировки
settings_form_data|Save form data|Сохранять данные форм
settings_dnt|Do Not Track|Не отслеживать
settings_cookies|Cookies|Файлы cookie
settings_third_party_cookies|Third-party cookies|Сторонние cookie
settings_third_party_needs_cookies|Enable cookies first|Сначала включите cookie
settings_bypass_copy|Allow copy & selection|Разрешить копирование и выделение
settings_copy_selection|Copy selection only|Копировать только выделенное
settings_site_permissions|Site permissions|Разрешения сайтов
settings_clear_history|Clear all history|Очистить всю историю
settings_clear_browsing|Clear browsing data|Очистить данные просмотра
settings_clear_all|Clear all data & reset|Очистить все данные и сбросить
settings_cache_size|Cache size|Размер кэша
settings_eruda|Eruda console|Консоль Eruda
settings_eruda_hint|Inject Eruda into pages|Внедрять Eruda в страницы
settings_full_screenshot|JavaScript full-page screenshots|Полные снимки через JavaScript
settings_devtools_console|Console|Консоль
settings_devtools_network|Network|Сеть
settings_devtools_proxy_all|Proxy all resources|Проксировать все ресурсы
settings_devtools_proxy_hint|Disabled by default; proxying all resources can be slower.|По умолчанию выключено; проксирование всех ресурсов может быть медленнее.
settings_devtools_elements|Elements|Элементы
settings_devtools_injector|JS Injector|JS-инжектор
settings_devtools_reset|Reset on navigation|Сбрасывать при переходе
settings_devtools_height|DevTools height|Высота DevTools
settings_devtools_opacity|DevTools opacity|Прозрачность DevTools
settings_about_version|Version %1$s|Версия %1$s
settings_about_tagline|A mobile browser with built-in developer tools|Мобильный браузер со встроенными инструментами разработчика
settings_about_github|GitHub|GitHub
settings_about_website|Website|Веб-сайт
settings_about_contact|Contact|Связаться
settings_about_report|Report a bug|Сообщить об ошибке
settings_about_report_hint|Share diagnostics with the developer|Поделиться диагностикой с разработчиком
settings_about_license|License: Apache-2.0|Лицензия: Apache-2.0
settings_about_oss|Open source|Открытый исходный код
settings_about_no_repo|Repository URL is not configured|URL репозитория не настроен
settings_about_no_email|No email address configured; use the share dialog|Адрес не настроен; используйте диалог отправки
settings_about_tools|Developer tools|Инструменты разработчика
settings_about_no_tracking|No tracking or analytics|Без отслеживания и аналитики
settings_about_local|All data stays on this device|Все данные остаются на устройстве
settings_background_playback|Background playback|Фоновое воспроизведение
settings_storage|Storage|Хранилище
settings_display|Display|Отображение
settings_behavior|Behavior|Поведение
settings_security|Security|Безопасность
settings_cache|Cache|Кэш
settings_invalid_url|Invalid URL|Некорректный URL
settings_saved|Settings saved|Настройки сохранены
settings_reset_done|Settings reset|Настройки сброшены
settings_restart_required|Restart required for this change|Для изменения нужен перезапуск
settings_change_applied|Change applied|Изменение применено
settings_header_key|Header name|Имя заголовка
settings_header_value|Header value|Значение заголовка
settings_header_add|Add header|Добавить заголовок
settings_header_delete|Delete header|Удалить заголовок
settings_ua_browser|Browser|Браузер
settings_ua_device|Device|Устройство
settings_ua_os|Operating system|Операционная система
settings_ua_phone|Phone|Телефон
settings_ua_tablet|Tablet|Планшет
settings_ua_desktop|Desktop|Компьютер
settings_ua_current|This device · recommended|Это устройство · рекомендуется
settings_ua_mobile|Mobile|Мобильный
settings_ua_desktop_chrome|Desktop Chrome|Chrome для компьютера
settings_ua_desktop_edge|Desktop Edge|Edge для компьютера
settings_ua_desktop_firefox|Desktop Firefox|Firefox для компьютера
settings_ua_android_chrome|Android Chrome|Android Chrome
settings_ua_android_firefox|Android Firefox|Android Firefox
settings_ua_iphone_safari|iPhone Safari|iPhone Safari
settings_ua_ipad_safari|iPad Safari|iPad Safari
settings_ua_ipados17|iPadOS 17|iPadOS 17
settings_ua_ios17|iOS 17|iOS 17
settings_ua_macos_safari|macOS Safari|macOS Safari
settings_ua_samsung|Samsung Internet|Samsung Internet
settings_ua_galaxy|Galaxy · Android|Galaxy · Android
settings_ua_opera|Opera Mobile|Opera Mobile
settings_ua_googlebot|Googlebot|Googlebot
settings_ua_bingbot|Bingbot|Bingbot
settings_ua_crawler|Search crawler|Поисковый робот
settings_ua_custom_placeholder|Paste a User-Agent|Вставьте User-Agent
webview_title|WebView settings|Настройки WebView
webview_storage|Storage|Хранилище
webview_display|Display|Отображение
webview_behavior|Behavior|Поведение
webview_security|Security|Безопасность
webview_cache|Cache|Кэш
webview_dom_storage|DOM Storage|DOM-хранилище
webview_file_access|File access|Доступ к файлам
webview_content_access|Content access|Доступ к контенту
webview_zoom|Zoom|Масштабирование
webview_builtin_zoom|Built-in zoom controls|Встроенные элементы масштаба
webview_wide_viewport|Wide viewport|Широкая область просмотра
webview_load_overview|Load with overview|Загружать с обзором
webview_text_autosizing|Text auto-sizing|Автоматический размер текста
webview_darkening|Algorithmic darkening (Android 13+)|Алгоритмическое затемнение (Android 13+)
webview_media_gesture|Media requires gesture|Для медиа требуется жест
webview_popups|JavaScript popups|Всплывающие окна JavaScript
webview_background_playback|Background playback|Фоновое воспроизведение
webview_mixed_content|Mixed content|Смешанный контент
webview_mixed_always|Always allow|Всегда разрешать
webview_mixed_never|Never allow|Никогда не разрешать
webview_mixed_compatibility|Compatibility|Совместимость
webview_cache_default|Default|По умолчанию
webview_cache_first|Cache first, then network|Сначала кэш, затем сеть
webview_cache_no|No cache|Без кэша
webview_cache_only|Cache only|Только кэш
webview_text_zoom|Text zoom|Масштаб текста
webview_dom_hint|Allow localStorage and sessionStorage|Разрешить localStorage и sessionStorage
webview_file_hint|Allow local file access (use with care)|Разрешить локальные файлы (осторожно)
webview_content_hint|Allow content:// access|Разрешить доступ к content://
webview_zoom_hint|Enable pinch-to-zoom|Разрешить масштабирование жестами
webview_popup_hint|Allow target=_blank windows|Разрешить окна target=_blank
webview_background_hint|Keep playing when leaving the page|Продолжать при уходе со страницы
webview_darkening_hint|Available on Android 13 and newer|Доступно на Android 13 и новее
webview_mixed_hint|Controls HTTP resources on HTTPS pages|Управляет HTTP-ресурсами на HTTPS-страницах
webview_cache_hint|Controls WebView cache behavior|Управляет кэшем WebView
webview_runtime_hint|Changes apply immediately to all tabs|Изменения применяются ко всем вкладкам сразу
webview_provider|WebView provider|Провайдер WebView
webview_provider_info|System WebView / Chrome|System WebView / Chrome
webview_advanced|Advanced WebView settings|Расширенные настройки WebView
adblock_title|AdBlock filters|Фильтры блокировки
adblock_list|Subscriptions|Подписки
adblock_add_url|Add by URL|Добавить по URL
adblock_import|Import from file|Импорт из файла
adblock_download|Download|Скачать
adblock_update|Update|Обновить
adblock_delete|Delete|Удалить
adblock_status_idle|Not downloaded|Не скачано
adblock_status_enqueued|Enqueued|В очереди
adblock_status_downloading|Downloading|Скачивание
adblock_status_installing|Installing|Установка
adblock_status_success|Success|Успешно
adblock_status_failed|Failed|Ошибка
adblock_status_cancelled|Cancelled|Отменено
adblock_custom|Custom filter|Пользовательский фильтр
adblock_custom_enable|Enable custom filter|Включить пользовательский фильтр
adblock_custom_hint|One rule per line. Custom exceptions take priority.|Одно правило в строке. Исключения имеют приоритет.
adblock_custom_invalid|Invalid rules were skipped: %1$d|Пропущено некорректных правил: %1$d
adblock_custom_discard|Discard unsaved changes?|Отменить несохранённые изменения?
adblock_custom_saved|Custom filter saved|Пользовательский фильтр сохранён
adblock_rules|Filter rules|Правила фильтра
adblock_rules_download_first|Download a filter first|Сначала скачайте фильтр
adblock_rules_count|%1$d rules|Правил: %1$d
adblock_rules_search|Search rules|Поиск правил
adblock_site_title|Blocked requests|Заблокированные запросы
adblock_site_toggle|Block on this site|Блокировать на этом сайте
adblock_site_disabled|Disabled for this site|Отключено для этого сайта
adblock_site_empty|No blocked requests|Нет заблокированных запросов
adblock_site_overflow|99+|99+
adblock_subscription_name|Subscription name|Название подписки
adblock_subscription_url|Subscription URL|URL подписки
adblock_subscription_default|EasyList|EasyList
adblock_subscription_empty|No subscriptions|Нет подписок
adblock_subscription_added|Subscription added|Подписка добавлена
adblock_subscription_removed|Subscription removed|Подписка удалена
adblock_download_started|Download started|Загрузка началась
adblock_download_failed|Download failed|Не удалось скачать
adblock_download_cancelled|Download cancelled|Загрузка отменена
adblock_filter_invalid|Invalid filter rule: %1$s|Некорректное правило: %1$s
adblock_block_element|Block element|Заблокировать элемент
adblock_block_confirm|Add this selector to the custom filter?|Добавить этот селектор в пользовательский фильтр?
adblock_element_hidden|Element hidden|Элемент скрыт
adblock_no_rules|No rules|Нет правил
adblock_default_seed|Default subscription|Подписка по умолчанию
adblock_last_update|Last update: %1$s|Последнее обновление: %1$s
adblock_never_updated|Never updated|Никогда не обновлялось
adblock_enable|Enable AdBlock|Включить AdBlock
adblock_disabled|Ad blocking is disabled|Блокировка отключена
adblock_site_count|Blocked: %1$d|Заблокировано: %1$d
adblock_custom_line|Line %1$d: %2$s|Строка %1$d: %2$s
adblock_custom_warnings|Filter warnings|Предупреждения фильтра
adblock_import_failed|Could not import filter|Не удалось импортировать фильтр
adblock_file_name|Filter file|Файл фильтра
adblock_rules_empty|No rules to show|Нет правил для показа
adblock_work_chain|Download → Install|Скачать → Установить
adblock_work_cancel|Cancel download|Отменить загрузку
adblock_work_retry|Retry download|Повторить загрузку
adblock_work_completed|Filter installed|Фильтр установлен
adblock_rule_comment|Comment|Комментарий
adblock_rule_network|Network rule|Сетевое правило
adblock_rule_cosmetic|Cosmetic rule|Косметическое правило
adblock_rule_exception|Exception|Исключение
adblock_rule_scriptlet|Scriptlet|Скриптлет
adblock_filter_url_hint|https://example.com/filter.txt|https://example.com/filter.txt
adblock_custom_placeholder|Enter filter rules…|Введите правила фильтра…
devtools_title|DevTools|DevTools
devtools_console|Console|Консоль
devtools_network|Network|Сеть
devtools_elements|Elements|Элементы
devtools_injector|JS Injector|JS-инжектор
devtools_storage|Storage|Хранилище
devtools_dom_tree|DOM tree|Дерево DOM
devtools_elements_refresh_hint|Refresh to inspect the current page.|Обновите, чтобы исследовать текущую страницу.
devtools_network_summary|%1$d requests · %2$s|Запросов: %1$d · %2$s
devtools_resize|Drag to resize|Перетащите для изменения размера
devtools_opacity|Opacity|Прозрачность
devtools_clear|Clear|Очистить
devtools_close|Close DevTools|Закрыть DevTools
devtools_console_placeholder|Evaluate JavaScript…|Выполнить JavaScript…
devtools_console_history|Console history|История консоли
devtools_console_history_empty|No console history|История консоли пуста
devtools_console_attach|Attach file|Прикрепить файл
devtools_console_details|Console message|Сообщение консоли
devtools_console_errors|Errors|Ошибки
devtools_console_warnings|Warnings|Предупреждения
devtools_console_info|Info|Информация
devtools_console_logs|Logs|Журналы
devtools_console_user|User input|Пользовательский ввод
devtools_console_repeat|Repeat|Повторить
devtools_console_recent|Recent|Недавние
devtools_console_run|Run|Запустить
devtools_console_file|[file] %1$s|[файл] %1$s
devtools_console_cleared|Console cleared|Консоль очищена
devtools_console_empty|Console is empty|Консоль пуста
devtools_console_copy|Copy message|Копировать сообщение
devtools_console_eval_error|JavaScript evaluation failed|Не удалось выполнить JavaScript
devtools_network_search|Filter network requests|Фильтр сетевых запросов
devtools_network_cached|Show cached requests|Показывать кэшированные запросы
devtools_network_general|General|Общее
devtools_network_request_headers|Request headers|Заголовки запроса
devtools_network_payload|Payload|Полезная нагрузка
devtools_network_response_headers|Response headers|Заголовки ответа
devtools_network_response|Response|Ответ
devtools_network_details|Request details|Детали запроса
devtools_network_empty|No network requests|Нет сетевых запросов
devtools_network_refresh|Refresh details|Обновить детали
devtools_network_reget|Fetch details (re-GET)|Получить детали (повторный GET)
devtools_network_copy_curl|Copy cURL|Копировать cURL
devtools_network_from_cache|From Cache|Из кэша
devtools_network_metadata|Metadata only (WebView)|Только метаданные (WebView)
devtools_network_metadata_hint|Headers or body are unavailable. Refresh details to re-fetch with GET.|Заголовки или тело недоступны. Обновите детали повторным GET.
devtools_network_truncated|Body truncated|Тело обрезано
devtools_network_failed|Failed|Ошибка
devtools_network_pending|Pending|Ожидание
devtools_network_status|Status|Статус
devtools_network_method|Method|Метод
devtools_network_type|Type|Тип
devtools_network_size|Size|Размер
devtools_network_time|Time|Время
devtools_network_initiator|Initiator|Инициатор
devtools_network_url|URL|URL
devtools_network_error|Error|Ошибка
devtools_network_headers_empty|No headers|Нет заголовков
devtools_network_body_empty|No body|Нет тела
devtools_network_format|Format|Формат
devtools_network_base64|Base64|Base64
devtools_network_large_hint|Highlighting disabled for large content|Подсветка отключена для большого содержимого
devtools_network_capture_limited|Early requests may be missing|Первые запросы могут отсутствовать
devtools_elements_pick|Pick element|Выбрать элемент
devtools_elements_search|Search CSS selector|Поиск CSS-селектора
devtools_elements_attributes|Attributes|Атрибуты
devtools_elements_text|Text|Текст
devtools_elements_children|Children (%1$d)|Дочерние элементы (%1$d)
devtools_elements_styles|Styles|Стили
devtools_elements_view|View|Вид
devtools_elements_rules|Matched rules (%1$d)|Совпавшие правила (%1$d)
devtools_elements_computed|Computed preview|Вычисленные стили
devtools_elements_inline|Inline styles|Встроенные стили
devtools_elements_add_style|Add style|Добавить стиль
devtools_elements_edit_style|Edit style|Изменить стиль
devtools_elements_property|Property|Свойство
devtools_elements_value|Value|Значение
devtools_elements_important|!important|!important
devtools_elements_delete_style|Delete style|Удалить стиль
devtools_elements_style_error|Invalid declaration|Некорректное объявление
devtools_elements_outer_html|Edit <%1$s>|Изменить <%1$s>
devtools_elements_save_dom|Save DOM|Сохранить DOM
devtools_elements_save_html|Save as HTML|Сохранить как HTML
devtools_elements_wrap|Wrap lines|Перенос строк
devtools_elements_delete|Delete node|Удалить узел
devtools_elements_hide|Hide node|Скрыть узел
devtools_elements_unhide|Unhide node|Показать узел
devtools_elements_highlight|Highlight node|Подсветить узел
devtools_elements_scroll|Scroll to node|Прокрутить к узлу
devtools_elements_block|Block element|Заблокировать элемент
devtools_elements_empty|No DOM tree available|Дерево DOM недоступно
devtools_elements_pick_hint|Tap an element on the page|Нажмите элемент на странице
devtools_elements_selected|Selected element|Выбранный элемент
devtools_elements_css|CSS selector|CSS-селектор
devtools_elements_refresh|Refresh DOM|Обновить DOM
devtools_elements_search_empty|No matching elements|Нет подходящих элементов
devtools_elements_subtree|Load subtree|Загрузить поддерево
devtools_elements_style_saved|Style saved|Стиль сохранён
devtools_elements_html_saved|HTML saved|HTML сохранён
devtools_elements_invalid_html|Invalid HTML|Некорректный HTML
devtools_elements_block_confirm|Add selector to custom filter?|Добавить селектор в пользовательский фильтр?
devtools_elements_hidden|Element hidden|Элемент скрыт
devtools_elements_unhidden|Element shown|Элемент показан
devtools_injector_title|JS Injector|JS-инжектор
devtools_injector_count|%1$d scripts|Скриптов: %1$d
devtools_injector_add|Add script|Добавить скрипт
devtools_injector_edit|Edit script|Изменить скрипт
devtools_injector_import|Import script|Импортировать скрипт
devtools_injector_delete|Delete script|Удалить скрипт
devtools_injector_delete_confirm|Delete this script?|Удалить этот скрипт?
devtools_injector_run|Run on current tab|Запустить в текущей вкладке
devtools_injector_auto|Auto-inject|Автовнедрение
devtools_injector_start|Inject on page start|Внедрять при начале загрузки
devtools_injector_finish|Inject on page finish|Внедрять при завершении загрузки
devtools_injector_empty|No scripts yet|Пока нет скриптов
devtools_injector_name|Script name|Название скрипта
devtools_injector_filename|File name|Имя файла
devtools_injector_editor|Script editor|Редактор скрипта
devtools_injector_saved|Script saved|Скрипт сохранён
devtools_injector_deleted|Script deleted|Скрипт удалён
devtools_injector_imported|Script imported|Скрипт импортирован
devtools_injector_failed|Could not run script|Не удалось запустить скрипт
devtools_injector_ran|Script ran|Скрипт выполнен
devtools_injector_discard|Discard unsaved changes?|Отменить несохранённые изменения?
devtools_injector_placeholder|// Write JavaScript here|// Напишите JavaScript здесь
devtools_injector_large|Large content: highlighting is disabled|Большой файл: подсветка отключена
devtools_injector_line_numbers|Line numbers|Номера строк
devtools_injector_wrap|Wrap lines|Перенос строк
devtools_editor_title|Editor|Редактор
devtools_editor_syntax|Syntax|Синтаксис
devtools_editor_loading|Loading editor…|Загрузка редактора…
devtools_editor_large|Large content: highlighting disabled|Большой контент: подсветка отключена
devtools_editor_limit|Editor limit: 2 MiB|Лимит редактора: 2 МиБ
devtools_editor_wrap|Wrap lines|Перенос строк
devtools_editor_lines|Line numbers|Номера строк
devtools_editor_plain|Plain text|Обычный текст
devtools_editor_html|HTML|HTML
devtools_editor_js|JavaScript|JavaScript
devtools_editor_json|JSON|JSON
devtools_editor_css|CSS|CSS
devtools_eruda|Eruda|Eruda
devtools_eruda_on|Eruda ON|Eruda ВКЛ
devtools_eruda_off|Eruda OFF|Eruda ВЫКЛ
devtools_eruda_hint|A separate in-page console|Отдельная консоль на странице
devtools_eruda_missing|Eruda asset is not available|Ресурс Eruda недоступен
pt_title|Developer tools|Инструменты разработчика
pt_network_lab|Network Lab|Network Lab
pt_storage|Storage Inspector|Инспектор хранилища
pt_overrides|Overrides & Mocks|Переопределения и моки
pt_api|API Workbench|API Workbench
pt_open|Open|Открыть
pt_report|Report a bug|Сообщить об ошибке
pt_report_title|Share diagnostics|Поделиться диагностикой
pt_report_notes|Steps to reproduce|Шаги для воспроизведения
pt_report_screenshot|Include visible screenshot|Включить видимый снимок
pt_report_include_console|Include console|Включить консоль
pt_report_include_network|Include network|Включить сеть
pt_report_include_page|Include page info|Включить информацию о странице
pt_report_bundle|Diagnostics ZIP|ZIP диагностики
pt_report_ready|Diagnostics ready to share|Диагностика готова к отправке
pt_report_failed|Could not create diagnostics|Не удалось создать диагностику
pt_report_hint|Review the archive before sharing; it may contain sensitive data.|Проверьте архив перед отправкой; он может содержать личные данные.
pt_capture_limited|Capture limited: early requests and WebSocket messages may be missing.|Захват ограничен: ранние запросы и сообщения WebSocket могут отсутствовать.
pt_capture_scope|Traffic from pages opened in DevSurf. Workers and Service Worker cache may be missing.|Трафик страниц, открытых в DevSurf. Workers и кэш Service Worker могут отсутствовать.
pt_metadata_only|Metadata only|Только метаданные
pt_metadata_hint|Some details are unavailable from WebView. Refresh to re-GET.|Некоторые детали недоступны в WebView. Обновите повторным GET.
pt_network_title|Network Lab|Network Lab
pt_network_live|Live capture|Живой захват
pt_network_pause|Pause|Пауза
pt_network_resume|Resume|Продолжить
pt_network_paused|Capture paused|Захват приостановлен
pt_network_clear|Clear|Очистить
pt_network_filters|Filters|Фильтры
pt_network_host|Host|Хост
pt_network_method|Method|Метод
pt_network_status|Status|Статус
pt_network_type|Type|Тип
pt_network_search|Search URL|Поиск URL
pt_network_cached|From Cache|Из кэша
pt_network_details|Request details|Детали запроса
pt_network_request|Request|Запрос
pt_network_response|Response|Ответ
pt_network_query|Query parameters|Параметры запроса
pt_network_headers|Headers|Заголовки
pt_network_body|Body|Тело
pt_network_refresh|Refresh details|Обновить детали
pt_network_copy_curl|Copy cURL|Копировать cURL
pt_network_edit_resend|Edit and resend|Изменить и отправить снова
pt_network_open_workbench|Open in API Workbench|Открыть в API Workbench
pt_network_export_har|Export HAR|Экспорт HAR
pt_network_export_frames|Export WebSocket frames|Экспорт кадров WebSocket
pt_network_export_json|JSON|JSON
pt_network_export_text|Text|Текст
pt_network_include_bodies|Include bodies|Включить тела
pt_network_include_cookie|Include Cookie / Authorization|Включить Cookie / Authorization
pt_network_redact|Redact known credentials|Скрыть известные учётные данные
pt_network_redact_hint|Known secrets are replaced with [REDACTED].|Известные секреты заменяются на [REDACTED].
pt_network_frames|WebSocket frames|Кадры WebSocket
pt_network_ws_sent|Sent|Отправлено
pt_network_ws_received|Received|Получено
pt_network_empty|No captured requests|Нет захваченных запросов
pt_network_tab|Tab|Вкладка
pt_network_all_tabs|All tabs|Все вкладки
pt_network_current_tab|Current tab|Текущая вкладка
pt_network_selected_tab|Selected tab|Выбранная вкладка
pt_network_truncated|Truncated|Обрезано
pt_network_body_base64|Base64|Base64
pt_network_body_text|Text|Текст
pt_network_status_code|Status code|Код статуса
pt_network_duration|Duration|Длительность
pt_network_size|Size|Размер
pt_network_initiator|Initiator|Инициатор
pt_network_from_cache|From Cache|Из кэша
pt_network_failed|Failed|Ошибка
pt_network_error|Error|Ошибка
pt_network_no_frames|No WebSocket frames|Нет кадров WebSocket
pt_network_har_saved|HAR saved|HAR сохранён
pt_network_frames_saved|Frames saved|Кадры сохранены
pt_network_export_failed|Export failed|Экспорт не удался
pt_network_capture_resumed|Capture resumed|Захват возобновлён
pt_network_capture_paused|Capture paused|Захват приостановлен
pt_network_capture_cleared|Capture cleared|Захват очищен
pt_network_refetch|Re-fetch request|Повторно получить запрос
pt_storage_title|Storage Inspector|Инспектор хранилища
pt_storage_origin|Origin|Источник
pt_storage_cookies|Cookies|Cookie
pt_storage_local|Local Storage|Локальное хранилище
pt_storage_session|Session Storage|Хранилище сессии
pt_storage_refresh|Refresh|Обновить
pt_storage_add|Add entry|Добавить запись
pt_storage_edit|Edit entry|Изменить запись
pt_storage_delete|Delete entry|Удалить запись
pt_storage_clear|Clear this site storage|Очистить хранилище сайта
pt_storage_clear_confirm|Clear storage for this origin?|Очистить хранилище этого источника?
pt_storage_empty|No entries|Нет записей
pt_storage_limited|Cookie attributes are limited by WebView; view-only.|WebView ограничивает атрибуты cookie; доступен только просмотр.
pt_storage_live|Live page storage|Хранилище активной страницы
pt_storage_read_only|Read-only preview|Предпросмотр только для чтения
pt_storage_cookie_name|Name|Имя
pt_storage_cookie_value|Value|Значение
pt_storage_cookie_domain|Domain|Домен
pt_storage_cookie_path|Path|Путь
pt_storage_cookie_expires|Expires (Unix ms; empty = session)|Истекает (Unix мс; пусто = сессия)
pt_storage_cookie_secure|Secure|Secure
pt_storage_cookie_http_only|HttpOnly|HttpOnly
pt_storage_cookie_host_only|Host-only|Только хост
pt_storage_cookie_attributes|Attributes|Атрибуты
pt_storage_cookie_edit_unavailable|Cookie attributes are unavailable; editing is disabled.|Атрибуты cookie недоступны; редактирование отключено.
pt_storage_key|Key|Ключ
pt_storage_value|Value|Значение
pt_storage_saved|Entry saved|Запись сохранена
pt_storage_deleted|Entry deleted|Запись удалена
pt_storage_cleared|Storage cleared|Хранилище очищено
pt_storage_failed|Storage operation failed|Операция хранилища не удалась
pt_storage_not_available|Storage is unavailable for this origin|Хранилище недоступно для этого источника
pt_storage_preview_hint|Preview storage is separate and read-only|Хранилище предпросмотра отдельно и только для чтения
pt_storage_live_hint|Editing updates the live page|Изменения применяются к активной странице
pt_overrides_title|Overrides & Mocks|Переопределения и моки
pt_overrides_empty|No override rules|Нет правил переопределения
pt_overrides_add|Add rule|Добавить правило
pt_overrides_edit|Edit rule|Изменить правило
pt_overrides_delete|Delete rule|Удалить правило
pt_overrides_delete_confirm|Delete this rule?|Удалить это правило?
pt_overrides_name|Rule name|Название правила
pt_overrides_pattern|URL pattern (glob: * and ?)|Шаблон URL (glob: * и ?)
pt_overrides_site|Site pattern|Шаблон сайта
pt_overrides_type|Rule type|Тип правила
pt_overrides_mock|Mock response|Фиктивный ответ
pt_overrides_local|Local override-file|Локальный файл
pt_overrides_status|Status code|Код статуса
pt_overrides_headers|Headers|Заголовки
pt_overrides_body|Body|Тело
pt_overrides_import|Import local file|Импорт локального файла
pt_overrides_apply|Apply|Применить
pt_overrides_test|Test match|Проверить совпадение
pt_overrides_test_url|URL to test|URL для проверки
pt_overrides_match|The rule matches|Правило совпадает
pt_overrides_no_match|The rule does not match|Правило не совпадает
pt_overrides_enabled|Enabled|Включено
pt_overrides_disabled|Disabled|Отключено
pt_overrides_up|Move up|Вверх
pt_overrides_down|Move down|Вниз
pt_overrides_reload|Reload the page to replace existing resources|Перезагрузите страницу, чтобы заменить ресурсы
pt_overrides_reload_action|Reload page|Перезагрузить страницу
pt_overrides_limit|Rules apply to subresource GET requests on the current site. Main documents, redirects and Service Worker cache are excluded.|Правила работают для GET-подресурсов текущего сайта. Основные документы, редиректы и кэш Service Worker исключены.
pt_overrides_saved|Rule saved|Правило сохранено
pt_overrides_deleted|Rule deleted|Правило удалено
pt_overrides_file_missing|Local file is missing|Локальный файл отсутствует
pt_overrides_invalid_status|Enter a status between 100 and 599|Введите статус от 100 до 599
pt_overrides_invalid_name|A name is required|Название обязательно
pt_overrides_invalid_pattern|A URL pattern is required|Требуется шаблон URL
pt_overrides_invalid_glob|Invalid glob pattern|Некорректный шаблон glob
pt_overrides_order|Rule order|Порядок правил
pt_overrides_first_match|First matching rule wins|Побеждает первое совпавшее правило
pt_overrides_file_name|File name|Имя файла
pt_overrides_content_type|Content-Type|Content-Type
pt_overrides_test_hint|Use * for any characters and ? for one character|Используйте * для любых символов и ? для одного
pt_overrides_body_text|Text body|Текстовое тело
pt_overrides_body_file|File body|Тело из файла
pt_overrides_mock_hint|The mock response is returned before the proxy|Фиктивный ответ возвращается до прокси
pt_overrides_site_hint|Leave empty to match the current site|Оставьте пустым для текущего сайта
aw_title|API Workbench|API Workbench
aw_new_request|New request|Новый запрос
aw_close_dirty|Discard unsaved changes?|Отменить несохранённые изменения?
aw_close_running|Cancel and close this running request?|Отменить и закрыть выполняющийся запрос?
aw_cancel_close|Cancel and close|Отменить и закрыть
aw_request|Request|Запрос
aw_response|Response|Ответ
aw_library|Library|Библиотека
aw_collections|Collections|Коллекции
aw_environments|Environments|Окружения
aw_saved_requests|Saved requests|Сохранённые запросы
aw_history|History|История
aw_new_collection|New collection|Новая коллекция
aw_save_request|Save request|Сохранить запрос
aw_copy_project|Copy into project|Копировать в проект
aw_method|Method|Метод
aw_url|URL|URL
aw_url_hint|https://example.com/{{path}}|https://example.com/{{path}}
aw_parameters|Parameters|Параметры
aw_headers|Headers|Заголовки
aw_auth|Auth|Аутентификация
aw_body|Body|Тело
aw_cookies|Cookies|Cookie
aw_options|Options|Параметры
aw_send|Send|Отправить
aw_cancel|Cancel|Отменить
aw_none|None|Нет
aw_basic|Basic|Basic
aw_bearer|Bearer token|Bearer-токен
aw_username|Username|Имя пользователя
aw_password|Password|Пароль
aw_token|Token|Токен
aw_secret_hint|Secrets are encrypted on this device|Секреты шифруются на устройстве
aw_body_none|None|Нет
aw_body_raw|Raw|Сырой текст
aw_body_form|Form-data|Form-data
aw_body_file|File|Файл
aw_body_text|Text|Текст
aw_body_language|Syntax language|Язык синтаксиса
aw_form_key|Key|Ключ
aw_form_value|Value|Значение
aw_form_file|File|Файл
aw_form_attach|Attach file|Прикрепить файл
aw_form_missing|Attached file is missing|Прикреплённый файл отсутствует
aw_use_api_cookies|Use API cookies|Использовать cookie API
aw_api_cookies_hint|API cookies are isolated from page cookies|Cookie API изолированы от cookie страницы
aw_follow_redirects|Follow redirects|Следовать редиректам
aw_verify_tls|Verify TLS|Проверять TLS
aw_tls_disabled|TLS verification disabled|Проверка TLS отключена
aw_timeout_connect|Connect timeout (seconds)|Таймаут соединения (секунды)
aw_timeout_read|Read timeout (seconds)|Таймаут чтения (секунды)
aw_timeout_write|Write timeout (seconds)|Таймаут записи (секунды)
aw_timeout_overall|Overall timeout (seconds)|Общий таймаут (секунды)
aw_timeout_hint|0 = unlimited|0 = без ограничения
aw_response_limit|Response limit (MiB)|Лимит ответа (МиБ)
aw_response_limit_hint|0 = unlimited|0 = без ограничения
aw_decompress|Decompress response|Распаковывать ответ
aw_connecting|Connecting…|Соединение…
aw_sending|Sending…|Отправка…
aw_receiving|Receiving…|Получение…
aw_complete|Complete|Завершено
aw_failed|Failed|Ошибка
aw_cancelled|Cancelled|Отменено
aw_interrupted|Interrupted|Прервано
aw_partial|Partial|Частично
aw_status|Status|Статус
aw_size|Size|Размер
aw_time|Time|Время
aw_body_formatted|Body – Formatted|Тело — форматировано
aw_body_raw_tab|Raw|Исходный текст
aw_preview|Preview|Предпросмотр
aw_data|Data|Данные
aw_exchange|Exchange|Обмен
aw_response_headers|Headers|Заголовки
aw_response_cookies|Cookies|Cookie
aw_preview_storage|Preview Storage|Хранилище предпросмотра
aw_preview_cookie|Cookie|Cookie
aw_preview_local|Local Storage|Локальное хранилище
aw_preview_session|Session Storage|Хранилище сессии
aw_preview_isolated|Preview is isolated: scripts, external requests and API cookies are disabled.|Предпросмотр изолирован: скрипты, внешние запросы и cookie API отключены.
aw_preview_limited|This WebView cannot provide isolated profiles; a restricted fallback preview is used.|WebView не поддерживает изолированные профили; используется ограниченный предпросмотр.
aw_preview_storage_hint|Preview storage is separate from API cookies and page storage.|Хранилище предпросмотра отдельно от cookie API и страницы.
aw_preview_text|Text preview is unavailable for this content type|Текстовый предпросмотр недоступен для этого типа
aw_preview_large|Open large preview|Открыть большой предпросмотр
aw_large_body_hint|Editor limit is 2 MiB; larger bodies are streamed from disk.|Лимит редактора — 2 МиБ; большие тела читаются с диска.
aw_body_search|Find in body|Поиск в теле
aw_body_find_next|Next match|Следующее совпадение
aw_body_find_previous|Previous match|Предыдущее совпадение
aw_body_no_matches|No matches|Нет совпадений
aw_body_match_count|%1$d of %2$d|%1$d из %2$d
aw_body_wrap|Wrap lines|Перенос строк
aw_body_lines|Line numbers|Номера строк
aw_body_syntax|Syntax|Синтаксис
aw_body_copy_fragment|Copy current fragment|Копировать текущий фрагмент
aw_body_formatted_toggle|Formatted / Raw|Форматировано / исходник
aw_body_open_with|Open with another app|Открыть в другом приложении
aw_body_save|Save file|Сохранить файл
aw_body_save_partial|Save partial file|Сохранить частичный файл
aw_data_mime|MIME type|Тип MIME
aw_data_filename|File name|Имя файла
aw_data_size|Size|Размер
aw_data_unknown|Unknown|Неизвестно
aw_data_deleted|File was removed from cache; metadata is still available|Файл удалён из кэша; метаданные сохранены
aw_exchange_redirects|Redirect chain|Цепочка редиректов
aw_exchange_empty|No redirects|Нет редиректов
aw_headers_unavailable|Actual headers are unavailable for old history entries|Фактические заголовки старых записей недоступны
aw_incomplete_body|The captured body is incomplete|Захваченное тело неполное
aw_incomplete_hint|The body was truncated; refetch before resending if needed.|Тело обрезано; при необходимости получите его повторно.
aw_refetch|Refetch|Получить заново
aw_import_curl|Import cURL|Импорт cURL
aw_copy_curl|Copy cURL|Копировать cURL
aw_curl_hint|Paste a cURL command|Вставьте команду cURL
aw_curl_invalid|Invalid cURL command|Некорректная команда cURL
aw_curl_imported|cURL imported|cURL импортирован
aw_env_name|Environment name|Название окружения
aw_env_active|Active environment|Активное окружение
aw_env_variables|Variables|Переменные
aw_env_key|Key|Ключ
aw_env_value|Value|Значение
aw_env_empty|No environments|Нет окружений
aw_env_add|Add environment|Добавить окружение
aw_env_delete|Delete environment|Удалить окружение
aw_env_saved|Environment saved|Окружение сохранено
aw_env_select|Select environment|Выбрать окружение
aw_collection_empty|No collections|Нет коллекций
aw_collection_name|Collection name|Название коллекции
aw_collection_add|Add collection|Добавить коллекцию
aw_collection_delete|Delete collection|Удалить коллекцию
aw_collection_saved|Collection saved|Коллекция сохранена
aw_saved_empty|No saved requests|Нет сохранённых запросов
aw_saved_name|Request name|Название запроса
aw_saved_success|Request saved|Запрос сохранён
aw_history_empty|No request history|История запросов пуста
aw_history_clear|Clear history|Очистить историю
aw_history_open|Open history entry|Открыть запись истории
aw_history_date|Date|Дата
aw_history_duration|Duration|Длительность
aw_history_status|Status|Статус
aw_history_body_missing|Body file is missing|Файл тела отсутствует
aw_no_response|No response yet|Ответа пока нет
aw_request_failed|Request failed|Запрос не удался
aw_request_cancelled|Request cancelled|Запрос отменён
aw_request_interrupted|Request interrupted|Запрос прерван
aw_request_partial|Partial response received|Получен частичный ответ
aw_invalid_url|Enter a valid URL|Введите корректный URL
aw_invalid_method|Enter a method|Введите метод
aw_invalid_header|Invalid header|Некорректный заголовок
aw_invalid_timeout|Invalid timeout|Некорректный таймаут
aw_invalid_limit|Invalid response limit|Некорректный лимит ответа
aw_upload_progress|Uploading %1$d%%|Отправка %1$d%%
aw_download_progress|Downloading %1$d%%|Получение %1$d%%
aw_response_limit_reached|Response limit reached|Достигнут лимит ответа
aw_redirect|Redirect|Редирект
aw_redirect_to|Redirect to %1$s|Редирект на %1$s
aw_request_tab|Request tab|Вкладка запроса
aw_close_tab|Close request|Закрыть запрос
aw_tab_dirty|Unsaved changes|Несохранённые изменения
aw_tab_running|Running|Выполняется
aw_body_file_missing|Body file is missing|Файл тела отсутствует
aw_auth_basic|Basic authentication|Базовая аутентификация
aw_auth_bearer|Bearer token|Bearer-токен
aw_auth_none|No authentication|Без аутентификации
aw_cookie_api|API cookies|Cookie API
aw_cookie_page|Page cookies|Cookie страницы
aw_cookie_shared|Shared between API requests|Общие для запросов API
aw_cookie_isolated|Isolated from page cookies|Изолированы от cookie страницы
aw_header_add|Add header|Добавить заголовок
aw_header_delete|Delete header|Удалить заголовок
aw_parameter_add|Add parameter|Добавить параметр
aw_parameter_delete|Delete parameter|Удалить параметр
aw_disabled|Disabled|Отключено
aw_enabled|Enabled|Включено
aw_key|Key|Ключ
aw_value|Value|Значение
aw_remove|Remove|Удалить
aw_edit|Edit|Изменить
aw_name|Name|Название
aw_save|Save|Сохранить
aw_close|Close|Закрыть
aw_clear|Clear|Очистить
aw_import|Import|Импорт
aw_export|Export|Экспорт
aw_copy|Copy|Копировать
aw_open|Open|Открыть
aw_refresh|Refresh|Обновить
aw_download|Download|Скачать
aw_share|Share|Поделиться
aw_cancelled_hint|The request was cancelled|Запрос отменён
aw_response_empty|Response body is empty|Тело ответа пусто
aw_response_binary|Binary response|Двоичный ответ
aw_response_text|Text response|Текстовый ответ
aw_preview_disabled|Preview disabled for this content|Предпросмотр отключён для этого содержимого
aw_open_large|Open large file|Открыть большой файл
aw_body_limit|Body limit|Лимит тела
aw_body_truncated|Body truncated|Тело обрезано
aw_body_complete|Body complete|Тело получено полностью
aw_body_partial|Body partial|Тело получено частично
aw_response_metadata|Response metadata|Метаданные ответа
aw_headers_actual|Actual headers|Фактические заголовки
aw_headers_recorded|Recorded headers|Записанные заголовки
aw_headers_unavailable_hint|Older entries may not contain actual headers|Старые записи могут не содержать фактические заголовки
aw_import_network|Import from Network Lab|Импорт из Network Lab
aw_import_network_incomplete|Captured body is incomplete; refetch if needed|Захваченное тело неполное; при необходимости получите заново
aw_import_network_refetch|Refetch captured request|Повторно получить захваченный запрос
aw_environment_variable|Environment variable|Переменная окружения
aw_variable_missing|Environment variable not found: %1$s|Переменная окружения не найдена: %1$s
aw_variable_replaced|Variables resolved|Переменные подставлены
aw_request_saved|Request saved|Запрос сохранён
aw_request_deleted|Request deleted|Запрос удалён
aw_request_loaded|Request loaded|Запрос загружен
aw_collection_selected|Collection selected|Коллекция выбрана
aw_env_selected|Environment selected|Окружение выбрано
aw_request_name_required|Request name is required|Название запроса обязательно
aw_file_picker|Choose file|Выберите файл
aw_file_size|File size|Размер файла
aw_file_mime|File MIME type|MIME-файл
aw_file_name|File name|Имя файла
aw_save_file|Save response file|Сохранить файл ответа
aw_open_file|Open response file|Открыть файл ответа
aw_copy_response|Copy response|Копировать ответ
aw_copy_headers|Copy headers|Копировать заголовки
aw_copy_url|Copy URL|Копировать URL
aw_copy_request|Copy request|Копировать запрос
aw_copy_curl_done|cURL copied|cURL скопирован
aw_import_curl_done|cURL imported|cURL импортирован
aw_import_failed|Import failed|Импорт не удался
aw_export_failed|Export failed|Экспорт не удался
aw_file_removed|File removed from cache|Файл удалён из кэша
aw_metadata_available|Metadata still available|Метаданные всё ещё доступны
aw_timeout_zero|0 means unlimited|0 означает без ограничения
aw_limit_zero|0 means unlimited|0 означает без ограничения
aw_tls_warning|Disabling TLS verification is unsafe|Отключение проверки TLS небезопасно
aw_redirect_chain|Redirect chain|Цепочка редиректов
aw_redirect_count|%1$d redirects|Редиректов: %1$d
aw_request_options|Request options|Параметры запроса
aw_request_body|Request body|Тело запроса
aw_response_body|Response body|Тело ответа
aw_request_headers|Request headers|Заголовки запроса
aw_response_headers_label|Response headers|Заголовки ответа
aw_form_data|Form data|Данные формы
aw_multipart|Multipart|Многокомпонентный
aw_raw_body|Raw body|Сырое тело
aw_file_body|File body|Тело файла
aw_auth_encrypted|Authentication secrets are encrypted|Секреты аутентификации зашифрованы
aw_no_auth|No authentication|Без аутентификации
aw_no_body|No body|Нет тела
aw_no_headers|No headers|Нет заголовков
aw_no_cookies|No cookies|Нет cookie
aw_no_parameters|No parameters|Нет параметров
aw_no_environment|No active environment|Нет активного окружения
aw_no_collection|No collection|Нет коллекции
aw_new_environment|New environment|Новое окружение
aw_new_collection|New collection|Новая коллекция
aw_delete_confirm|Delete this item?|Удалить этот элемент?
aw_delete_environment|Delete environment|Удалить окружение
aw_delete_collection|Delete collection|Удалить коллекцию
aw_delete_request|Delete request|Удалить запрос
aw_delete_history|Delete history entry|Удалить запись истории
aw_clear_history_confirm|Clear all request history?|Очистить всю историю запросов?
aw_request_complete|Request complete|Запрос завершён
aw_request_sending|Sending request|Отправка запроса
aw_request_receiving|Receiving response|Получение ответа
aw_request_connecting|Connecting|Соединение
aw_request_running|Request running|Запрос выполняется
aw_request_idle|Ready|Готово
aw_request_stop|Stop request|Остановить запрос
aw_request_retry|Retry request|Повторить запрос
aw_request_duplicate|Duplicate request|Дублировать запрос
aw_request_open|Open request|Открыть запрос
aw_request_close|Close request|Закрыть запрос
aw_request_rename|Rename request|Переименовать запрос
aw_request_export|Export request|Экспортировать запрос
aw_request_import|Import request|Импортировать запрос
aw_request_copy|Copy request|Копировать запрос
aw_request_paste|Paste request|Вставить запрос
aw_request_clear|Clear request|Очистить запрос
aw_request_reset|Reset request|Сбросить запрос
aw_request_dirty|Unsaved changes|Несохранённые изменения
aw_request_saved_hint|Saved requests are local|Сохранённые запросы локальные
aw_request_history_hint|History is local|История локальная
aw_request_environments_hint|Variables are replaced with {{name}}|Переменные заменяются через {{name}}
aw_request_cookies_hint|API cookies are not shared with pages|Cookie API не используются страницами
aw_request_preview_hint|Preview is isolated|Предпросмотр изолирован
aw_request_security_hint|TLS verification is recommended|Рекомендуется проверка TLS
aw_request_response_limit|Response limit|Лимит ответа
aw_request_timeout|Timeout|Таймаут
aw_request_follow_redirects|Follow redirects|Следовать редиректам
aw_request_decompress|Decompress|Распаковывать
aw_request_verify_tls|Verify TLS|Проверять TLS
aw_request_body_type|Body type|Тип тела
aw_request_auth_type|Authentication type|Тип аутентификации
aw_request_method_custom|Custom method|Пользовательский метод
aw_request_parameters_hint|Parameters are appended to the URL|Параметры добавляются к URL
aw_request_headers_hint|Headers are sent with the request|Заголовки отправляются с запросом
aw_request_auth_hint|Authentication is applied to the request|Аутентификация применяется к запросу
aw_request_body_hint|Body is sent with the request|Тело отправляется с запросом
aw_request_options_hint|Options apply to this request|Параметры применяются к этому запросу
aw_request_cookies_toggle|Use API cookies|Использовать cookie API
aw_request_cookie_clear|Clear API cookies|Очистить cookie API
aw_request_cookie_count|%1$d cookies|Cookie: %1$d
aw_request_cookie_empty|No API cookies|Нет cookie API
aw_request_cookie_saved|API cookies saved|Cookie API сохранены
aw_request_cookie_cleared|API cookies cleared|Cookie API очищены
aw_request_cookie_domain|Domain|Домен
aw_request_cookie_path|Path|Путь
aw_request_cookie_expires|Expires|Истекает
aw_request_cookie_secure|Secure|Secure
aw_request_cookie_http_only|HttpOnly|HttpOnly
aw_request_cookie_host_only|Host-only|Только хост
aw_request_cookie_name|Name|Имя
aw_request_cookie_value|Value|Значение
aw_request_cookie_attributes|Attributes|Атрибуты
aw_request_cookie_edit|Edit cookie|Изменить cookie
aw_request_cookie_delete|Delete cookie|Удалить cookie
aw_request_cookie_add|Add cookie|Добавить cookie
aw_request_cookie_limited|Cookie attributes may be limited|Атрибуты cookie могут быть ограничены
aw_request_cookie_view_only|View-only cookie|Cookie только для просмотра
aw_request_cookie_refresh|Refresh cookies|Обновить cookie
aw_request_cookie_clear_confirm|Clear API cookies?|Очистить cookie API?
aw_request_cookie_clear_done|API cookies cleared|Cookie API очищены
aw_request_cookie_import|Import cookies|Импорт cookie
aw_request_cookie_export|Export cookies|Экспорт cookie
aw_request_cookie_copy|Copy cookie|Копировать cookie
aw_request_cookie_paste|Paste cookie|Вставить cookie
aw_request_cookie_invalid|Invalid cookie|Некорректный cookie
aw_request_cookie_saved_done|Cookie saved|Cookie сохранён
aw_request_cookie_deleted|Cookie deleted|Cookie удалён
aw_request_cookie_updated|Cookie updated|Cookie обновлён
aw_request_cookie_missing|Cookie not found|Cookie не найден
aw_request_cookie_empty_value|Empty cookie value|Пустое значение cookie
aw_request_cookie_expired|Cookie expired|Срок cookie истёк
aw_request_cookie_session|Session cookie|Сессионный cookie
aw_request_cookie_persistent|Persistent cookie|Постоянный cookie
aw_request_cookie_secure_hint|Only sent over HTTPS|Отправляется только по HTTPS
aw_request_cookie_http_hint|Not accessible to JavaScript|Недоступен JavaScript
aw_request_cookie_host_hint|Only sent to the exact host|Отправляется только точному хосту
aw_request_cookie_domain_hint|Sent to the domain and subdomains|Отправляется домену и поддоменам
aw_request_cookie_path_hint|Sent to matching paths|Отправляется подходящим путям
aw_request_cookie_expires_hint|Unix milliseconds; empty means session|Unix-миллисекунды; пусто — сессия
aw_request_cookie_name_hint|Cookie name|Имя cookie
aw_request_cookie_value_hint|Cookie value|Значение cookie
aw_request_cookie_attributes_hint|Cookie attributes|Атрибуты cookie
aw_request_cookie_save|Save cookie|Сохранить cookie
aw_request_cookie_cancel|Cancel cookie edit|Отменить изменение cookie
aw_request_cookie_confirm|Confirm cookie change|Подтвердить изменение cookie
aw_request_cookie_discard|Discard cookie changes?|Отменить изменения cookie?
aw_request_cookie_clear_all|Clear all API cookies|Очистить все cookie API
aw_request_cookie_clear_all_confirm|Clear all API cookies?|Очистить все cookie API?
aw_request_cookie_clear_all_done|All API cookies cleared|Все cookie API очищены
aw_request_cookie_count_label|Cookie count|Количество cookie
aw_request_cookie_list|Cookie list|Список cookie
aw_request_cookie_details|Cookie details|Детали cookie
aw_request_cookie_empty_list|Cookie list is empty|Список cookie пуст
aw_request_cookie_loading|Loading cookies…|Загрузка cookie…
aw_request_cookie_failed|Could not load cookies|Не удалось загрузить cookie
aw_request_cookie_ready|Cookies ready|Cookie готовы
aw_request_cookie_refresh_done|Cookies refreshed|Cookie обновлены
aw_request_cookie_import_done|Cookies imported|Cookie импортированы
aw_request_cookie_export_done|Cookies exported|Cookie экспортированы
aw_request_cookie_copy_done|Cookie copied|Cookie скопирован
aw_request_cookie_paste_done|Cookie pasted|Cookie вставлен
aw_request_cookie_invalid_name|Invalid cookie name|Некорректное имя cookie
aw_request_cookie_invalid_domain|Invalid cookie domain|Некорректный домен cookie
aw_request_cookie_invalid_path|Invalid cookie path|Некорректный путь cookie
aw_request_cookie_invalid_expiry|Invalid expiry|Некорректная дата истечения
aw_request_cookie_invalid_value|Invalid cookie value|Некорректное значение cookie
aw_request_cookie_invalid_attributes|Invalid cookie attributes|Некорректные атрибуты cookie
aw_request_cookie_secure_only|Secure only|Только secure
aw_request_cookie_http_only|HTTP only|Только HTTP
aw_request_cookie_host_only_label|Host only|Только хост
aw_request_cookie_domain_label|Domain|Домен
aw_request_cookie_path_label|Path|Путь
aw_request_cookie_expires_label|Expires|Истекает
aw_request_cookie_name_label|Name|Имя
aw_request_cookie_value_label|Value|Значение
aw_request_cookie_attributes_label|Attributes|Атрибуты
aw_request_cookie_session_label|Session|Сессия
aw_request_cookie_persistent_label|Persistent|Постоянный
aw_request_cookie_edit_label|Edit cookie|Изменить cookie
aw_request_cookie_delete_label|Delete cookie|Удалить cookie
aw_request_cookie_add_label|Add cookie|Добавить cookie
aw_request_cookie_clear_label|Clear cookies|Очистить cookie
aw_request_cookie_refresh_label|Refresh cookies|Обновить cookie
aw_request_cookie_import_label|Import cookies|Импорт cookie
aw_request_cookie_export_label|Export cookies|Экспорт cookie
aw_request_cookie_copy_label|Copy cookie|Копировать cookie
aw_request_cookie_paste_label|Paste cookie|Вставить cookie
aw_request_cookie_save_label|Save cookie|Сохранить cookie
aw_request_cookie_cancel_label|Cancel cookie edit|Отменить изменение cookie
aw_request_cookie_confirm_label|Confirm cookie change|Подтвердить изменение cookie
aw_request_cookie_discard_label|Discard cookie changes|Отменить изменения cookie
aw_request_cookie_clear_all_label|Clear all cookies|Очистить все cookie
aw_request_cookie_clear_all_confirm_label|Clear all cookies?|Очистить все cookie?
aw_request_cookie_clear_all_done_label|All cookies cleared|Все cookie очищены
aw_request_cookie_count_label_text|Cookie count|Количество cookie
aw_request_cookie_list_label|Cookie list|Список cookie
aw_request_cookie_details_label|Cookie details|Детали cookie
aw_request_cookie_empty_list_label|Cookie list is empty|Список cookie пуст
aw_request_cookie_loading_label|Loading cookies|Загрузка cookie
aw_request_cookie_failed_label|Could not load cookies|Не удалось загрузить cookie
aw_request_cookie_ready_label|Cookies ready|Cookie готовы
aw_request_cookie_refresh_done_label|Cookies refreshed|Cookie обновлены
aw_request_cookie_import_done_label|Cookies imported|Cookie импортированы
aw_request_cookie_export_done_label|Cookies exported|Cookie экспортированы
aw_request_cookie_copy_done_label|Cookie copied|Cookie скопирован
aw_request_cookie_paste_done_label|Cookie pasted|Cookie вставлен
aw_request_cookie_invalid_name_label|Invalid cookie name|Некорректное имя cookie
aw_request_cookie_invalid_domain_label|Invalid cookie domain|Некорректный домен cookie
aw_request_cookie_invalid_path_label|Invalid cookie path|Некорректный путь cookie
aw_request_cookie_invalid_expiry_label|Invalid expiry|Некорректная дата истечения
aw_request_cookie_invalid_value_label|Invalid cookie value|Некорректное значение cookie
aw_request_cookie_invalid_attributes_label|Invalid cookie attributes|Некорректные атрибуты cookie
cookie_title|Cookies|Cookie
cookie_name|Name|Имя
cookie_value|Value|Значение
cookie_domain|Domain|Домен
cookie_path|Path|Путь
cookie_expires|Expires|Истекает
cookie_secure|Secure|Secure
cookie_http_only|HttpOnly|HttpOnly
cookie_host_only|Host-only|Только хост
cookie_attributes|Attributes|Атрибуты
cookie_session|Session|Сессия
cookie_limited|Cookie attributes are limited by WebView|WebView ограничивает атрибуты cookie
cookie_view_only|View-only|Только просмотр
cookie_edit_unavailable|Editing unavailable: attributes are hidden by WebView|Редактирование недоступно: WebView скрывает атрибуты
cookie_clear|Clear cookies|Очистить cookie
cookie_clear_confirm|Clear cookies for this site?|Очистить cookie этого сайта?
cookie_cleared|Cookies cleared|Cookie очищены
cookie_add|Add cookie|Добавить cookie
cookie_edit|Edit cookie|Изменить cookie
cookie_delete|Delete cookie|Удалить cookie
cookie_saved|Cookie saved|Cookie сохранён
cookie_deleted|Cookie deleted|Cookie удалён
cookie_invalid|Invalid cookie|Некорректный cookie
cookie_expiry_hint|Unix milliseconds; empty means session|Unix-миллисекунды; пусто — сессия
cookie_empty|No cookies|Нет cookie
cookie_refresh|Refresh cookies|Обновить cookie
cookie_copy|Copy cookie|Копировать cookie
cookie_import|Import cookies|Импорт cookie
cookie_export|Export cookies|Экспорт cookie
cookie_api_hint|API cookies are separate from page cookies|Cookie API отдельно от cookie страницы
cookie_preview_hint|Preview storage is separate|Хранилище предпросмотра отдельно
cookie_site_hint|Changes apply to the live page|Изменения применяются к активной странице
cookie_attributes_hint|Attributes may be unavailable in CookieManager|CookieManager может не отдавать атрибуты
cookie_secure_hint|Only sent over HTTPS|Отправляется только по HTTPS
cookie_http_hint|Not accessible to JavaScript|Недоступен JavaScript
cookie_host_hint|Only sent to the exact host|Отправляется только точному хосту
cookie_domain_hint|Sent to the domain and subdomains|Отправляется домену и поддоменам
cookie_path_hint|Sent to matching paths|Отправляется подходящим путям
cookie_name_hint|Cookie name|Имя cookie
cookie_value_hint|Cookie value|Значение cookie
cookie_expiry_invalid|Invalid expiry date|Некорректная дата истечения
cookie_expiry_session|Session cookie|Сессионный cookie
cookie_expiry_persistent|Persistent cookie|Постоянный cookie
cookie_count|%1$d cookies|Cookie: %1$d
cookie_limited_badge|Limited|Ограничено
cookie_view_only_badge|View-only|Только просмотр
cookie_live_badge|Live|Активно
cookie_preview_badge|Preview|Предпросмотр
cookie_api_badge|API|API
cookie_page_badge|Page|Страница
cookie_clear_all|Clear all|Очистить всё
cookie_clear_all_confirm|Clear all cookies?|Очистить все cookie?
cookie_clear_all_done|All cookies cleared|Все cookie очищены
cookie_refresh_done|Cookies refreshed|Cookie обновлены
cookie_import_done|Cookies imported|Cookie импортированы
cookie_export_done|Cookies exported|Cookie экспортированы
cookie_copy_done|Cookie copied|Cookie скопирован
cookie_invalid_name|Invalid cookie name|Некорректное имя cookie
cookie_invalid_domain|Invalid cookie domain|Некорректный домен cookie
cookie_invalid_path|Invalid cookie path|Некорректный путь cookie
cookie_invalid_value|Invalid cookie value|Некорректное значение cookie
cookie_invalid_attributes|Invalid cookie attributes|Некорректные атрибуты cookie
cookie_missing|Cookie not found|Cookie не найден
cookie_empty_value|Empty cookie value|Пустое значение cookie
cookie_expired|Cookie expired|Срок cookie истёк
cookie_persistent|Persistent cookie|Постоянный cookie
cookie_secure_only|Secure only|Только secure
cookie_http_only_label|HTTP only|Только HTTP
cookie_host_only_label|Host only|Только хост
cookie_domain_label|Domain|Домен
cookie_path_label|Path|Путь
cookie_expires_label|Expires|Истекает
cookie_name_label|Name|Имя
cookie_value_label|Value|Значение
cookie_attributes_label|Attributes|Атрибуты
cookie_session_label|Session|Сессия
cookie_persistent_label|Persistent|Постоянный
cookie_edit_label|Edit cookie|Изменить cookie
cookie_delete_label|Delete cookie|Удалить cookie
cookie_add_label|Add cookie|Добавить cookie
cookie_clear_label|Clear cookies|Очистить cookie
cookie_refresh_label|Refresh cookies|Обновить cookie
cookie_import_label|Import cookies|Импорт cookie
cookie_export_label|Export cookies|Экспорт cookie
cookie_copy_label|Copy cookie|Копировать cookie
cookie_save_label|Save cookie|Сохранить cookie
cookie_cancel_label|Cancel cookie edit|Отменить изменение cookie
cookie_confirm_label|Confirm cookie change|Подтвердить изменение cookie
cookie_discard_label|Discard cookie changes|Отменить изменения cookie
cookie_clear_all_label|Clear all cookies|Очистить все cookie
cookie_clear_all_confirm_label|Clear all cookies?|Очистить все cookie?
cookie_clear_all_done_label|All cookies cleared|Все cookie очищены
cookie_count_label|Cookie count|Количество cookie
cookie_list_label|Cookie list|Список cookie
cookie_details_label|Cookie details|Детали cookie
cookie_empty_list_label|Cookie list is empty|Список cookie пуст
cookie_loading_label|Loading cookies|Загрузка cookie
cookie_failed_label|Could not load cookies|Не удалось загрузить cookie
cookie_ready_label|Cookies ready|Cookie готовы
cookie_refresh_done_label|Cookies refreshed|Cookie обновлены
cookie_import_done_label|Cookies imported|Cookie импортированы
cookie_export_done_label|Cookies exported|Cookie экспортированы
cookie_copy_done_label|Cookie copied|Cookie скопирован
cookie_invalid_name_label|Invalid cookie name|Некорректное имя cookie
cookie_invalid_domain_label|Invalid cookie domain|Некорректный домен cookie
cookie_invalid_path_label|Invalid cookie path|Некорректный путь cookie
cookie_invalid_expiry_label|Invalid expiry|Некорректная дата истечения
cookie_invalid_value_label|Invalid cookie value|Некорректное значение cookie
cookie_invalid_attributes_label|Invalid cookie attributes|Некорректные атрибуты cookie
cookie_secure_only_label|Secure only|Только secure
cookie_http_only_badge|HTTP only|Только HTTP
cookie_host_only_badge|Host only|Только хост
cookie_domain_badge|Domain|Домен
cookie_path_badge|Path|Путь
cookie_expires_badge|Expires|Истекает
cookie_name_badge|Name|Имя
cookie_value_badge|Value|Значение
cookie_attributes_badge|Attributes|Атрибуты
cookie_session_badge|Session|Сессия
cookie_persistent_badge|Persistent|Постоянный
cookie_edit_badge|Edit cookie|Изменить cookie
cookie_delete_badge|Delete cookie|Удалить cookie
cookie_add_badge|Add cookie|Добавить cookie
cookie_clear_badge|Clear cookies|Очистить cookie
cookie_refresh_badge|Refresh cookies|Обновить cookie
cookie_import_badge|Import cookies|Импорт cookie
cookie_export_badge|Export cookies|Экспорт cookie
cookie_copy_badge|Copy cookie|Копировать cookie
cookie_save_badge|Save cookie|Сохранить cookie
cookie_cancel_badge|Cancel cookie edit|Отменить изменение cookie
cookie_confirm_badge|Confirm cookie change|Подтвердить изменение cookie
cookie_discard_badge|Discard cookie changes|Отменить изменения cookie
cookie_clear_all_badge|Clear all cookies|Очистить все cookie
cookie_clear_all_confirm_badge|Clear all cookies?|Очистить все cookie?
cookie_clear_all_done_badge|All cookies cleared|Все cookie очищены
cookie_count_badge|Cookie count|Количество cookie
cookie_list_badge|Cookie list|Список cookie
cookie_details_badge|Cookie details|Детали cookie
cookie_empty_list_badge|Cookie list is empty|Список cookie пуст
cookie_loading_badge|Loading cookies|Загрузка cookie
cookie_failed_badge|Could not load cookies|Не удалось загрузить cookie
cookie_ready_badge|Cookies ready|Cookie готовы
cookie_refresh_done_badge|Cookies refreshed|Cookie обновлены
cookie_import_done_badge|Cookies imported|Cookie импортированы
cookie_export_done_badge|Cookies exported|Cookie экспортированы
cookie_copy_done_badge|Cookie copied|Cookie скопирован
cookie_invalid_name_badge|Invalid cookie name|Некорректное имя cookie
cookie_invalid_domain_badge|Invalid cookie domain|Некорректный домен cookie
cookie_invalid_path_badge|Invalid cookie path|Некорректный путь cookie
cookie_invalid_expiry_badge|Invalid expiry|Некорректная дата истечения
cookie_invalid_value_badge|Invalid cookie value|Некорректное значение cookie
cookie_invalid_attributes_badge|Invalid cookie attributes|Некорректные атрибуты cookie
cookie_secure_only_badge|Secure only|Только secure
cookie_http_only_text|HTTP only|Только HTTP
cookie_host_only_text|Host only|Только хост
cookie_domain_text|Domain|Домен
cookie_path_text|Path|Путь
cookie_expires_text|Expires|Истекает
cookie_name_text|Name|Имя
cookie_value_text|Value|Значение
cookie_attributes_text|Attributes|Атрибуты
cookie_session_text|Session|Сессия
cookie_persistent_text|Persistent|Постоянный
cookie_edit_text|Edit cookie|Изменить cookie
cookie_delete_text|Delete cookie|Удалить cookie
cookie_add_text|Add cookie|Добавить cookie
cookie_clear_text|Clear cookies|Очистить cookie
cookie_refresh_text|Refresh cookies|Обновить cookie
cookie_import_text|Import cookies|Импорт cookie
cookie_export_text|Export cookies|Экспорт cookie
cookie_copy_text|Copy cookie|Копировать cookie
cookie_save_text|Save cookie|Сохранить cookie
cookie_cancel_text|Cancel cookie edit|Отменить изменение cookie
cookie_confirm_text|Confirm cookie change|Подтвердить изменение cookie
cookie_discard_text|Discard cookie changes|Отменить изменения cookie
cookie_clear_all_text|Clear all cookies|Очистить все cookie
cookie_clear_all_confirm_text|Clear all cookies?|Очистить все cookie?
cookie_clear_all_done_text|All cookies cleared|Все cookie очищены
cookie_count_text|Cookie count|Количество cookie
cookie_list_text|Cookie list|Список cookie
cookie_details_text|Cookie details|Детали cookie
cookie_empty_list_text|Cookie list is empty|Список cookie пуст
cookie_loading_text|Loading cookies|Загрузка cookie
cookie_failed_text|Could not load cookies|Не удалось загрузить cookie
cookie_ready_text|Cookies ready|Cookie готовы
cookie_refresh_done_text|Cookies refreshed|Cookie обновлены
cookie_import_done_text|Cookies imported|Cookie импортированы
cookie_export_done_text|Cookies exported|Cookie экспортированы
cookie_copy_done_text|Cookie copied|Cookie скопирован
cookie_invalid_name_text|Invalid cookie name|Некорректное имя cookie
cookie_invalid_domain_text|Invalid cookie domain|Некорректный домен cookie
cookie_invalid_path_text|Invalid cookie path|Некорректный путь cookie
cookie_invalid_expiry_text|Invalid expiry|Некорректная дата истечения
cookie_invalid_value_text|Invalid cookie value|Некорректное значение cookie
cookie_invalid_attributes_text|Invalid cookie attributes|Некорректные атрибуты cookie
cookie_secure_only_text|Secure only|Только secure
cookie_http_only_hint_text|HTTP only|Только HTTP
cookie_host_only_hint_text|Host only|Только хост
cookie_domain_hint_text|Domain|Домен
cookie_path_hint_text|Path|Путь
cookie_expires_hint_text|Expires|Истекает
cookie_name_hint_text|Name|Имя
cookie_value_hint_text|Value|Значение
cookie_attributes_hint_text|Attributes|Атрибуты
cookie_session_hint_text|Session|Сессия
cookie_persistent_hint_text|Persistent|Постоянный
cookie_edit_hint_text|Edit cookie|Изменить cookie
cookie_delete_hint_text|Delete cookie|Удалить cookie
cookie_add_hint_text|Add cookie|Добавить cookie
cookie_clear_hint_text|Clear cookies|Очистить cookie
cookie_refresh_hint_text|Refresh cookies|Обновить cookie
cookie_import_hint_text|Import cookies|Импорт cookie
cookie_export_hint_text|Export cookies|Экспорт cookie
cookie_copy_hint_text|Copy cookie|Копировать cookie
cookie_save_hint_text|Save cookie|Сохранить cookie
cookie_cancel_hint_text|Cancel cookie edit|Отменить изменение cookie
cookie_confirm_hint_text|Confirm cookie change|Подтвердить изменение cookie
cookie_discard_hint_text|Discard cookie changes|Отменить изменения cookie
cookie_clear_all_hint_text|Clear all cookies|Очистить все cookie
cookie_clear_all_confirm_hint_text|Clear all cookies?|Очистить все cookie?
cookie_clear_all_done_hint_text|All cookies cleared|Все cookie очищены
cookie_count_hint_text|Cookie count|Количество cookie
cookie_list_hint_text|Cookie list|Список cookie
cookie_details_hint_text|Cookie details|Детали cookie
cookie_empty_list_hint_text|Cookie list is empty|Список cookie пуст
cookie_loading_hint_text|Loading cookies|Загрузка cookie
cookie_failed_hint_text|Could not load cookies|Не удалось загрузить cookie
cookie_ready_hint_text|Cookies ready|Cookie готовы
cookie_refresh_done_hint_text|Cookies refreshed|Cookie обновлены
cookie_import_done_hint_text|Cookies imported|Cookie импортированы
cookie_export_done_hint_text|Cookies exported|Cookie экспортированы
cookie_copy_done_hint_text|Cookie copied|Cookie скопирован
cookie_invalid_name_hint_text|Invalid cookie name|Некорректное имя cookie
cookie_invalid_domain_hint_text|Invalid cookie domain|Некорректный домен cookie
cookie_invalid_path_hint_text|Invalid cookie path|Некорректный путь cookie
cookie_invalid_expiry_hint_text|Invalid expiry|Некорректная дата истечения
cookie_invalid_value_hint_text|Invalid cookie value|Некорректное значение cookie
cookie_invalid_attributes_hint_text|Invalid cookie attributes|Некорректные атрибуты cookie
cookie_secure_only_hint_text|Secure only|Только secure
cookie_http_only_message|HTTP only|Только HTTP
cookie_host_only_message|Host only|Только хост
cookie_domain_message|Domain|Домен
cookie_path_message|Path|Путь
cookie_expires_message|Expires|Истекает
cookie_name_message|Name|Имя
cookie_value_message|Value|Значение
cookie_attributes_message|Attributes|Атрибуты
cookie_session_message|Session|Сессия
cookie_persistent_message|Persistent|Постоянный
cookie_edit_message|Edit cookie|Изменить cookie
cookie_delete_message|Delete cookie|Удалить cookie
cookie_add_message|Add cookie|Добавить cookie
cookie_clear_message|Clear cookies|Очистить cookie
cookie_refresh_message|Refresh cookies|Обновить cookie
cookie_import_message|Import cookies|Импорт cookie
cookie_export_message|Export cookies|Экспорт cookie
cookie_copy_message|Copy cookie|Копировать cookie
cookie_save_message|Save cookie|Сохранить cookie
cookie_cancel_message|Cancel cookie edit|Отменить изменение cookie
cookie_confirm_message|Confirm cookie change|Подтвердить изменение cookie
cookie_discard_message|Discard cookie changes|Отменить изменения cookie
cookie_clear_all_message|Clear all cookies|Очистить все cookie
cookie_clear_all_confirm_message|Clear all cookies?|Очистить все cookie?
cookie_clear_all_done_message|All cookies cleared|Все cookie очищены
cookie_count_message|Cookie count|Количество cookie
cookie_list_message|Cookie list|Список cookie
cookie_details_message|Cookie details|Детали cookie
cookie_empty_list_message|Cookie list is empty|Список cookie пуст
cookie_loading_message|Loading cookies|Загрузка cookie
cookie_failed_message|Could not load cookies|Не удалось загрузить cookie
cookie_ready_message|Cookies ready|Cookie готовы
cookie_refresh_done_message|Cookies refreshed|Cookie обновлены
cookie_import_done_message|Cookies imported|Cookie импортированы
cookie_export_done_message|Cookies exported|Cookie экспортированы
cookie_copy_done_message|Cookie copied|Cookie скопирован
cookie_invalid_name_message|Invalid cookie name|Некорректное имя cookie
cookie_invalid_domain_message|Invalid cookie domain|Некорректный домен cookie
cookie_invalid_path_message|Invalid cookie path|Некорректный путь cookie
cookie_invalid_expiry_message|Invalid expiry|Некорректная дата истечения
cookie_invalid_value_message|Invalid cookie value|Некорректное значение cookie
cookie_invalid_attributes_message|Invalid cookie attributes|Некорректные атрибуты cookie
cookie_secure_only_message|Secure only|Только secure
'''
# Duplicate keys are intentionally collapsed; last value wins.
entries = {}
for line in source.splitlines():
    if not line.strip(): continue
    key, en, ru = line.split('|', 2)
    entries[key] = (en, ru)
# Additional non-cookie keys make the full bilingual catalogue useful to all screens.
extra = {
'dialog_confirm': ('Confirm', 'Подтвердить'), 'dialog_delete': ('Delete', 'Удалить'), 'dialog_discard': ('Discard changes', 'Отменить изменения'), 'dialog_selection': ('Select an option', 'Выберите вариант'), 'dialog_close': ('Close', 'Закрыть'), 'dialog_warning': ('Warning', 'Предупреждение'), 'dialog_error': ('Error', 'Ошибка'), 'dialog_information': ('Information', 'Информация'), 'dialog_unsaved': ('Discard unsaved changes?', 'Отменить несохранённые изменения?'), 'dialog_delete_script': ('Delete this script?', 'Удалить этот скрипт?'), 'dialog_clear_storage': ('Clear this site storage?', 'Очистить хранилище этого сайта?'), 'dialog_close_dirty': ('Discard unsaved changes?', 'Отменить несохранённые изменения?'), 'dialog_close_running': ('Cancel and close this running request?', 'Отменить и закрыть выполняющийся запрос?'), 'dialog_block_element': ('Block this element?', 'Заблокировать этот элемент?'), 'dialog_ssl': ('Your connection is not private', 'Ваше соединение не защищено'), 'dialog_safe_browsing': ('This site may be unsafe', 'Этот сайт может быть небезопасен'), 'dialog_site_permission': ('Site permission', 'Разрешение сайта'), 'dialog_custom_ua': ('Custom User-Agent', 'Пользовательский User-Agent'), 'dialog_language': ('Language', 'Язык'), 'dialog_theme': ('Theme', 'Тема'), 'dialog_search_engine': ('Search engine', 'Поисковая система'), 'dialog_start_page': ('Start page', 'Стартовая страница'), 'dialog_text_zoom': ('Text size', 'Размер текста'), 'dialog_custom_headers': ('Custom headers', 'Пользовательские заголовки'), 'dialog_clear_data': ('Clear all data & reset?', 'Очистить все данные и сбросить?'), 'dialog_clear_history': ('Clear all history?', 'Очистить всю историю?'), 'dialog_clear_browsing': ('Clear browsing data?', 'Очистить данные просмотра?'), 'dialog_permission': ('Permission request', 'Запрос разрешения'), 'dialog_http_auth': ('HTTP authentication', 'HTTP-аутентификация'), 'dialog_client_cert': ('Client certificate', 'Клиентский сертификат'), 'dialog_geolocation': ('Location access', 'Доступ к местоположению'), 'dialog_before_unload': ('Leave this page?', 'Покинуть эту страницу?'), 'dialog_external': ('Open in another app?', 'Открыть в другом приложении?'), 'dialog_render_gone': ('Page renderer stopped', 'Процесс страницы остановлен'), 'dialog_provider': ('WebView provider unavailable', 'Провайдер WebView недоступен'), 'dialog_open_file': ('Open file', 'Открыть файл'), 'dialog_save_file': ('Save file', 'Сохранить файл'), 'dialog_choose_folder': ('Choose folder', 'Выбрать папку'), 'dialog_import': ('Import', 'Импорт'), 'dialog_export': ('Export', 'Экспорт'), 'dialog_share': ('Share', 'Поделиться'), 'dialog_copy': ('Copy', 'Копировать'), 'dialog_download': ('Download', 'Скачать'), 'dialog_print': ('Print', 'Печать'), 'dialog_screenshot': ('Screenshot', 'Снимок экрана'), 'dialog_reload': ('Reload', 'Перезагрузить'), 'dialog_exit': ('Exit', 'Выход'), 'dialog_cancel': ('Cancel', 'Отмена'), 'dialog_ok': ('OK', 'ОК'), 'dialog_yes': ('Yes', 'Да'), 'dialog_no': ('No', 'Нет'), 'dialog_apply': ('Apply', 'Применить'), 'dialog_reset': ('Reset', 'Сбросить'), 'dialog_restore': ('Restore', 'Восстановить'), 'dialog_continue': ('Continue', 'Продолжить'), 'dialog_details': ('Details', 'Подробности'), 'dialog_help': ('Help', 'Помощь'), 'dialog_more': ('More', 'Ещё'), 'dialog_less': ('Less', 'Меньше'), 'dialog_expand': ('Expand', 'Развернуть'), 'dialog_collapse': ('Collapse', 'Свернуть'), 'dialog_show': ('Show', 'Показать'), 'dialog_hide': ('Hide', 'Скрыть'), 'dialog_retry': ('Retry', 'Повторить'), 'dialog_done': ('Done', 'Готово'), 'dialog_next': ('Next', 'Далее'), 'dialog_back': ('Back', 'Назад'), 'dialog_skip': ('Skip', 'Пропустить'), 'dialog_start': ('Start', 'Начать'), 'dialog_finish': ('Finish', 'Завершить'), 'dialog_save': ('Save', 'Сохранить'), 'dialog_edit': ('Edit', 'Изменить'), 'dialog_add': ('Add', 'Добавить'), 'dialog_remove': ('Remove', 'Удалить'), 'dialog_clear': ('Clear', 'Очистить'), 'dialog_refresh': ('Refresh', 'Обновить'), 'dialog_open': ('Open', 'Открыть'), 'dialog_close_all': ('Close all', 'Закрыть всё'), 'dialog_new': ('New', 'Создать'), 'dialog_rename': ('Rename', 'Переименовать'), 'dialog_duplicate': ('Duplicate', 'Дублировать'), 'dialog_move': ('Move', 'Переместить'), 'dialog_sort': ('Sort', 'Сортировать'), 'dialog_filter': ('Filter', 'Фильтр'), 'dialog_search': ('Search', 'Поиск'), 'dialog_select': ('Select', 'Выбрать'), 'dialog_change': ('Change', 'Изменить'), 'dialog_choose': ('Choose', 'Выбрать'), 'dialog_preview': ('Preview', 'Предпросмотр'), 'dialog_send': ('Send', 'Отправить'), 'dialog_pause': ('Pause', 'Пауза'), 'dialog_resume': ('Resume', 'Продолжить'), 'dialog_stop': ('Stop', 'Остановить'), 'dialog_run': ('Run', 'Запустить'), 'dialog_attach': ('Attach', 'Прикрепить'), 'dialog_paste': ('Paste', 'Вставить'), 'dialog_clipboard': ('Clipboard', 'Буфер обмена'), 'dialog_url': ('URL', 'URL'), 'dialog_name': ('Name', 'Название'), 'dialog_value': ('Value', 'Значение'), 'dialog_key': ('Key', 'Ключ'), 'dialog_type': ('Type', 'Тип'), 'dialog_status': ('Status', 'Статус'), 'dialog_size': ('Size', 'Размер'), 'dialog_time': ('Time', 'Время'), 'dialog_path': ('Path', 'Путь'), 'dialog_host': ('Host', 'Хост'), 'dialog_domain': ('Domain', 'Домен'), 'dialog_origin': ('Origin', 'Источник'), 'dialog_port': ('Port', 'Порт'), 'dialog_scheme': ('Scheme', 'Схема'), 'dialog_method': ('Method', 'Метод'), 'dialog_headers': ('Headers', 'Заголовки'), 'dialog_body': ('Body', 'Тело'), 'dialog_query': ('Query', 'Запрос'), 'dialog_response': ('Response', 'Ответ'), 'dialog_request': ('Request', 'Запрос'), 'dialog_file': ('File', 'Файл'), 'dialog_folder': ('Folder', 'Папка'), 'dialog_format': ('Format', 'Формат'), 'dialog_language': ('Language', 'Язык'), 'dialog_theme': ('Theme', 'Тема'), 'dialog_engine': ('Search engine', 'Поисковая система'), 'dialog_start_page': ('Start page', 'Стартовая страница'), 'dialog_custom_url': ('Custom URL', 'Пользовательский URL'), 'dialog_text_zoom': ('Text size', 'Размер текста'), 'dialog_custom_headers': ('Custom headers', 'Пользовательские заголовки'), 'dialog_user_agent': ('User-Agent', 'User-Agent'), 'dialog_certificate': ('Certificate', 'Сертификат'), 'dialog_page_info': ('Page info', 'Информация о странице'), 'dialog_blocked': ('Blocked requests', 'Заблокированные запросы'), 'dialog_shortcuts': ('Shortcuts', 'Ярлыки'), 'dialog_tabs': ('Tabs', 'Вкладки'), 'dialog_history': ('History', 'История'), 'dialog_settings': ('Settings', 'Настройки'), 'dialog_tools': ('Developer tools', 'Инструменты разработчика'), 'dialog_network': ('Network Lab', 'Network Lab'), 'dialog_storage': ('Storage Inspector', 'Инспектор хранилища'), 'dialog_overrides': ('Overrides & Mocks', 'Переопределения и моки'), 'dialog_workbench': ('API Workbench', 'API Workbench'), 'dialog_console': ('Console', 'Консоль'), 'dialog_elements': ('Elements', 'Элементы'), 'dialog_injector': ('JS Injector', 'JS-инжектор'), 'dialog_eruda': ('Eruda', 'Eruda'), 'dialog_about': ('About', 'О приложении'), 'dialog_license': ('License', 'Лицензия'), 'dialog_contact': ('Contact', 'Связаться'), 'dialog_report': ('Report a bug', 'Сообщить об ошибке'), 'dialog_welcome': ('Welcome', 'Добро пожаловать'), 'dialog_setup': ('Setup', 'Настройка'), 'dialog_summary': ('Your setup', 'Ваши настройки'), 'dialog_coach': ('Your DevTools are here', 'Ваши DevTools здесь'), 'dialog_find': ('Find on page', 'Найти на странице'), 'dialog_save_page': ('Save page', 'Сохранить страницу'), 'dialog_downloads': ('Downloads', 'Загрузки'), 'dialog_media': ('Media', 'Медиа'), 'dialog_permission_denied': ('Permission denied', 'Разрешение отклонено'), 'dialog_permission_granted': ('Permission granted', 'Разрешение предоставлено'), 'dialog_permission_remember': ('Remember for this site', 'Запомнить для этого сайта'), 'dialog_permission_camera': ('Camera', 'Камера'), 'dialog_permission_microphone': ('Microphone', 'Микрофон'), 'dialog_permission_location': ('Location', 'Местоположение'), 'dialog_permission_protected_media': ('Protected media', 'Защищённый контент'), 'dialog_permission_other': ('Other', 'Другое'), 'dialog_permission_allow': ('Allow', 'Разрешить'), 'dialog_permission_deny': ('Deny', 'Запретить'), 'dialog_permission_ask': ('Ask', 'Спрашивать'), 'dialog_permission_clear': ('Clear permissions', 'Очистить разрешения'), 'dialog_permission_clear_confirm': ('Clear all site permissions?', 'Очистить все разрешения сайтов?'), 'dialog_permission_cleared': ('Permissions cleared', 'Разрешения очищены'), 'dialog_permission_count': ('%1$d permissions', 'Разрешений: %1$d'), 'dialog_permission_empty': ('No site permissions', 'Нет разрешений сайтов'), 'dialog_permission_failed': ('Could not apply permission', 'Не удалось применить разрешение'), 'dialog_permission_saved': ('Permission saved', 'Разрешение сохранено'), 'dialog_permission_deleted': ('Permission deleted', 'Разрешение удалено'), 'dialog_permission_updated': ('Permission updated', 'Разрешение обновлено'), 'dialog_permission_origin': ('Origin', 'Источник'), 'dialog_permission_type': ('Permission', 'Разрешение'), 'dialog_permission_decision': ('Decision', 'Решение'), 'dialog_permission_updated_at': ('Updated', 'Обновлено'), 'dialog_permission_allow_once': ('Allow once', 'Разрешить один раз'), 'dialog_permission_allow_always': ('Always allow', 'Всегда разрешать'), 'dialog_permission_deny_once': ('Deny once', 'Запретить один раз'), 'dialog_permission_deny_always': ('Always deny', 'Всегда запрещать'), 'dialog_permission_ask_again': ('Ask again', 'Спрашивать снова'), 'dialog_permission_remember_hint': ('Remember this decision for this site', 'Запомнить это решение для сайта'), 'dialog_permission_site_hint': ('Site permissions are stored locally', 'Разрешения сайтов хранятся локально'), 'dialog_permission_clear_hint': ('Clear all saved site decisions', 'Очистить все сохранённые решения сайтов'), 'dialog_permission_reset': ('Reset permissions', 'Сбросить разрешения'), 'dialog_permission_reset_confirm': ('Reset all site permissions?', 'Сбросить все разрешения сайтов?'), 'dialog_permission_reset_done': ('Permissions reset', 'Разрешения сброшены'), 'dialog_permission_reset_failed': ('Could not reset permissions', 'Не удалось сбросить разрешения'), 'dialog_permission_reset_hint': ('This removes saved decisions for all sites', 'Удаляются сохранённые решения для всех сайтов'), 'dialog_permission_reset_warning': ('This cannot be undone', 'Это действие нельзя отменить'), 'dialog_permission_reset_title': ('Reset site permissions', 'Сбросить разрешения сайтов'), 'dialog_permission_reset_message': ('All saved site permissions will be cleared', 'Все сохранённые разрешения сайтов будут очищены'), 'dialog_permission_reset_action': ('Reset', 'Сбросить'), 'dialog_permission_reset_cancel': ('Cancel', 'Отмена'), 'dialog_permission_reset_ok': ('OK', 'ОК'), 'dialog_permission_reset_yes': ('Yes', 'Да'), 'dialog_permission_reset_no': ('No', 'Нет'), 'dialog_permission_reset_confirm_title': ('Confirm reset', 'Подтвердите сброс'), 'dialog_permission_reset_confirm_message': ('Are you sure?', 'Вы уверены?'), 'dialog_permission_reset_confirm_action': ('Reset', 'Сбросить'), 'dialog_permission_reset_confirm_cancel': ('Cancel', 'Отмена'), 'dialog_permission_reset_confirm_ok': ('OK', 'ОК'), 'dialog_permission_reset_confirm_yes': ('Yes', 'Да'), 'dialog_permission_reset_confirm_no': ('No', 'Нет'),
'action_undo': ('Undo', 'Отменить'), 'action_reload': ('Reload', 'Перезагрузить'), 'action_open': ('Open', 'Открыть'), 'action_close': ('Close', 'Закрыть'), 'action_save': ('Save', 'Сохранить'), 'action_share': ('Share', 'Поделиться'), 'action_copy': ('Copy', 'Копировать'), 'action_delete': ('Delete', 'Удалить'), 'action_add': ('Add', 'Добавить'), 'action_edit': ('Edit', 'Изменить'), 'action_import': ('Import', 'Импорт'), 'action_export': ('Export', 'Экспорт'), 'action_download': ('Download', 'Скачать'), 'action_print': ('Print', 'Печать'), 'action_refresh': ('Refresh', 'Обновить'), 'action_retry': ('Try again', 'Повторить'), 'action_cancel': ('Cancel', 'Отмена'), 'action_confirm': ('Confirm', 'Подтвердить'), 'action_apply': ('Apply', 'Применить'), 'action_reset': ('Reset', 'Сбросить'), 'action_restore': ('Restore', 'Восстановить'), 'action_continue': ('Continue', 'Продолжить'), 'action_details': ('Details', 'Подробности'), 'action_help': ('Help', 'Помощь'), 'action_more': ('More', 'Ещё'), 'action_less': ('Less', 'Меньше'), 'action_expand': ('Expand', 'Развернуть'), 'action_collapse': ('Collapse', 'Свернуть'), 'action_show': ('Show', 'Показать'), 'action_hide': ('Hide', 'Скрыть'), 'action_done': ('Done', 'Готово'), 'action_next': ('Next', 'Далее'), 'action_back': ('Back', 'Назад'), 'action_skip': ('Skip', 'Пропустить'), 'action_start': ('Start', 'Начать'), 'action_finish': ('Finish', 'Завершить'), 'action_run': ('Run', 'Запустить'), 'action_attach': ('Attach', 'Прикрепить'), 'action_paste': ('Paste', 'Вставить'), 'action_select': ('Select', 'Выбрать'), 'action_change': ('Change', 'Изменить'), 'action_choose': ('Choose', 'Выбрать'), 'action_preview': ('Preview', 'Предпросмотр'), 'action_send': ('Send', 'Отправить'), 'action_pause': ('Pause', 'Пауза'), 'action_resume': ('Resume', 'Продолжить'), 'action_stop': ('Stop', 'Остановить'), 'action_new': ('New', 'Создать'), 'action_rename': ('Rename', 'Переименовать'), 'action_duplicate': ('Duplicate', 'Дублировать'), 'action_move': ('Move', 'Переместить'), 'action_sort': ('Sort', 'Сортировать'), 'action_filter': ('Filter', 'Фильтр'), 'action_search': ('Search', 'Поиск'), 'action_clear': ('Clear', 'Очистить'), 'action_remove': ('Remove', 'Удалить'), 'action_reorder': ('Reorder', 'Изменить порядок'), 'action_pin': ('Pin', 'Закрепить'), 'action_unpin': ('Unpin', 'Открепить'), 'action_inspect': ('Inspect', 'Исследовать'), 'action_block': ('Block', 'Заблокировать'), 'action_unblock': ('Unblock', 'Разблокировать'), 'action_allow': ('Allow', 'Разрешить'), 'action_deny': ('Deny', 'Запретить'), 'action_grant': ('Grant', 'Предоставить'), 'action_revoke': ('Revoke', 'Отозвать'), 'action_enable': ('Enable', 'Включить'), 'action_disable': ('Disable', 'Отключить'), 'action_toggle': ('Toggle', 'Переключить'), 'action_expand_all': ('Expand all', 'Развернуть всё'), 'action_collapse_all': ('Collapse all', 'Свернуть всё'), 'action_show_all': ('Show all', 'Показать всё'), 'action_hide_all': ('Hide all', 'Скрыть всё'), 'action_select_all': ('Select all', 'Выбрать всё'), 'action_deselect_all': ('Deselect all', 'Снять выделение'), 'action_copy_url': ('Copy URL', 'Копировать URL'), 'action_copy_link': ('Copy link', 'Копировать ссылку'), 'action_copy_text': ('Copy text', 'Копировать текст'), 'action_copy_image': ('Copy image link', 'Копировать ссылку на изображение'), 'action_open_new_tab': ('Open in new tab', 'Открыть в новой вкладке'), 'action_open_external': ('Open in external browser', 'Открыть во внешнем браузере'), 'action_download_link': ('Download link', 'Скачать ссылку'), 'action_download_image': ('Download image', 'Скачать изображение'), 'action_save_image': ('Save image', 'Сохранить изображение'), 'action_inspect_element': ('Inspect element', 'Исследовать элемент'), 'action_show_full_url': ('Show full URL', 'Показать полный URL'), 'action_hide_full_url': ('Hide full URL', 'Скрыть полный URL'), 'action_reload_clear': ('Reload & clear', 'Перезагрузить и очистить'), 'action_create_shortcut': ('Create shortcut', 'Создать ярлык'), 'action_customize_shortcuts': ('Customize shortcuts', 'Настроить ярлыки'), 'action_find': ('Find on page', 'Найти на странице'), 'action_page_info': ('Page info', 'Информация о странице'), 'action_desktop': ('Desktop site', 'Полная версия'), 'action_eruda': ('Eruda', 'Eruda'), 'action_block_element': ('Block element', 'Заблокировать элемент'), 'action_save_page': ('Save page', 'Сохранить страницу'), 'action_screenshot': ('Screenshot', 'Снимок экрана'), 'action_history': ('History', 'История'), 'action_settings': ('Settings', 'Настройки'), 'action_tools': ('Developer tools', 'Инструменты разработчика'), 'action_exit': ('Exit', 'Выход'), 'action_report': ('Report a bug', 'Сообщить об ошибке'), 'action_contact': ('Contact', 'Связаться'), 'action_about': ('About', 'О приложении'), 'action_license': ('License', 'Лицензия'), 'action_website': ('Website', 'Веб-сайт'), 'action_github': ('GitHub', 'GitHub'), 'action_email': ('Email', 'Электронная почта'), 'action_open_settings': ('Open settings', 'Открыть настройки'), 'action_clear_cache': ('Clear app cache', 'Очистить кэш приложения'), 'action_provider_info': ('Provider info', 'Информация о провайдере'), 'action_proceed': ('Proceed anyway', 'Всё равно продолжить'), 'action_go_back': ('Go back', 'Вернуться'), 'action_visit_anyway': ('Visit anyway', 'Всё равно перейти'), 'action_leave': ('Leave', 'Покинуть'), 'action_stay': ('Stay', 'Остаться'), 'action_allow_once': ('Allow once', 'Разрешить один раз'), 'action_allow_always': ('Always allow', 'Всегда разрешать'), 'action_deny_once': ('Deny once', 'Запретить один раз'), 'action_deny_always': ('Always deny', 'Всегда запрещать'), 'action_ask_again': ('Ask again', 'Спрашивать снова'), 'action_remember': ('Remember for this site', 'Запомнить для этого сайта'), 'action_clear_permissions': ('Clear permissions', 'Очистить разрешения'), 'action_clear_history': ('Clear history', 'Очистить историю'), 'action_clear_browsing': ('Clear browsing data', 'Очистить данные просмотра'), 'action_clear_all': ('Clear all data & reset', 'Очистить все данные и сбросить'), 'action_restart': ('Restart', 'Перезапустить'), 'action_reboot': ('Reboot', 'Перезагрузить устройство'), 'action_force_stop': ('Force-stop', 'Принудительно остановить'), 'action_update': ('Update', 'Обновить'), 'action_install': ('Install', 'Установить'), 'action_uninstall': ('Uninstall', 'Удалить'), 'action_reinstall': ('Reinstall', 'Переустановить'), 'action_download_again': ('Download again', 'Скачать снова'), 'action_cancel_download': ('Cancel download', 'Отменить загрузку'), 'action_retry_download': ('Retry download', 'Повторить загрузку'), 'action_update_filter': ('Update filter', 'Обновить фильтр'), 'action_delete_filter': ('Delete filter', 'Удалить фильтр'), 'action_import_filter': ('Import filter', 'Импортировать фильтр'), 'action_add_filter': ('Add filter', 'Добавить фильтр'), 'action_enable_filter': ('Enable filter', 'Включить фильтр'), 'action_disable_filter': ('Disable filter', 'Отключить фильтр'), 'action_custom_filter': ('Custom filter', 'Пользовательский фильтр'), 'action_filter_rules': ('Filter rules', 'Правила фильтра'), 'action_block_site': ('Block on this site', 'Блокировать на этом сайте'), 'action_unblock_site': ('Disable for this site', 'Отключить для этого сайта'), 'action_test_match': ('Test match', 'Проверить совпадение'), 'action_apply_rule': ('Apply rule', 'Применить правило'), 'action_delete_rule': ('Delete rule', 'Удалить правило'), 'action_move_up': ('Move up', 'Вверх'), 'action_move_down': ('Move down', 'Вниз'), 'action_import_file': ('Import file', 'Импортировать файл'), 'action_export_har': ('Export HAR', 'Экспорт HAR'), 'action_export_frames': ('Export frames', 'Экспорт кадров'), 'action_copy_curl': ('Copy cURL', 'Копировать cURL'), 'action_import_curl': ('Import cURL', 'Импорт cURL'), 'action_open_workbench': ('Open in API Workbench', 'Открыть в API Workbench'), 'action_edit_resend': ('Edit and resend', 'Изменить и отправить снова'), 'action_refetch': ('Refetch', 'Получить заново'), 'action_refresh_details': ('Refresh details', 'Обновить детали'), 'action_pause_capture': ('Pause capture', 'Приостановить захват'), 'action_resume_capture': ('Resume capture', 'Возобновить захват'), 'action_clear_capture': ('Clear capture', 'Очистить захват'), 'action_export_diagnostics': ('Export diagnostics', 'Экспорт диагностики'), 'action_share_diagnostics': ('Share diagnostics', 'Поделиться диагностикой'), 'action_report_bug': ('Report a bug', 'Сообщить об ошибке'), 'action_save_request': ('Save request', 'Сохранить запрос'), 'action_new_request': ('New request', 'Новый запрос'), 'action_close_request': ('Close request', 'Закрыть запрос'), 'action_send_request': ('Send request', 'Отправить запрос'), 'action_cancel_request': ('Cancel request', 'Отменить запрос'), 'action_retry_request': ('Retry request', 'Повторить запрос'), 'action_duplicate_request': ('Duplicate request', 'Дублировать запрос'), 'action_delete_request': ('Delete request', 'Удалить запрос'), 'action_open_request': ('Open request', 'Открыть запрос'), 'action_import_request': ('Import request', 'Импортировать запрос'), 'action_export_request': ('Export request', 'Экспортировать запрос'), 'action_copy_request': ('Copy request', 'Копировать запрос'), 'action_paste_request': ('Paste request', 'Вставить запрос'), 'action_clear_request': ('Clear request', 'Очистить запрос'), 'action_reset_request': ('Reset request', 'Сбросить запрос'), 'action_save_response': ('Save response', 'Сохранить ответ'), 'action_open_response': ('Open response', 'Открыть ответ'), 'action_copy_response': ('Copy response', 'Копировать ответ'), 'action_save_partial': ('Save partial', 'Сохранить частично'), 'action_open_with': ('Open with another app', 'Открыть в другом приложении'), 'action_copy_fragment': ('Copy current fragment', 'Копировать текущий фрагмент'), 'action_formatted': ('Formatted', 'Форматировано'), 'action_raw': ('Raw', 'Исходный текст'), 'action_preview': ('Preview', 'Предпросмотр'), 'action_data': ('Data', 'Данные'), 'action_headers': ('Headers', 'Заголовки'), 'action_cookies': ('Cookies', 'Cookie'), 'action_exchange': ('Exchange', 'Обмен'), 'action_find_next': ('Find next', 'Следующее'), 'action_find_previous': ('Find previous', 'Предыдущее'), 'action_wrap': ('Wrap lines', 'Перенос строк'), 'action_line_numbers': ('Line numbers', 'Номера строк'), 'action_syntax': ('Syntax', 'Синтаксис'), 'action_large_preview': ('Open large preview', 'Открыть большой предпросмотр'), 'action_new_collection': ('New collection', 'Новая коллекция'), 'action_new_environment': ('New environment', 'Новое окружение'), 'action_delete_collection': ('Delete collection', 'Удалить коллекцию'), 'action_delete_environment': ('Delete environment', 'Удалить окружение'), 'action_select_environment': ('Select environment', 'Выбрать окружение'), 'action_add_variable': ('Add variable', 'Добавить переменную'), 'action_delete_variable': ('Delete variable', 'Удалить переменную'), 'action_add_header': ('Add header', 'Добавить заголовок'), 'action_delete_header': ('Delete header', 'Удалить заголовок'), 'action_add_parameter': ('Add parameter', 'Добавить параметр'), 'action_delete_parameter': ('Delete parameter', 'Удалить параметр'), 'action_attach_file': ('Attach file', 'Прикрепить файл'), 'action_clear_cookies': ('Clear cookies', 'Очистить cookie'), 'action_edit_cookie': ('Edit cookie', 'Изменить cookie'), 'action_delete_cookie': ('Delete cookie', 'Удалить cookie'), 'action_add_cookie': ('Add cookie', 'Добавить cookie'), 'action_refresh_cookies': ('Refresh cookies', 'Обновить cookie'), 'action_import_cookies': ('Import cookies', 'Импорт cookie'), 'action_export_cookies': ('Export cookies', 'Экспорт cookie'), 'action_copy_cookie': ('Copy cookie', 'Копировать cookie'), 'action_paste_cookie': ('Paste cookie', 'Вставить cookie'), 'action_clear_storage': ('Clear storage', 'Очистить хранилище'), 'action_refresh_storage': ('Refresh storage', 'Обновить хранилище'), 'action_add_entry': ('Add entry', 'Добавить запись'), 'action_edit_entry': ('Edit entry', 'Изменить запись'), 'action_delete_entry': ('Delete entry', 'Удалить запись'), 'action_clear_site_storage': ('Clear site storage', 'Очистить хранилище сайта'), 'action_clear_site_cookies': ('Clear site cookies', 'Очистить cookie сайта'), 'action_clear_site_data': ('Clear site data', 'Очистить данные сайта'), 'action_clear_all_data': ('Clear all data', 'Очистить все данные'), 'action_reset_app': ('Reset app', 'Сбросить приложение'), 'action_restart_app': ('Restart app', 'Перезапустить приложение'), 'action_exit_app': ('Exit app', 'Выйти из приложения'), 'action_open_home': ('Open Home', 'Открыть главную'), 'action_open_url': ('Open URL', 'Открыть URL'), 'action_search_web': ('Search web', 'Поиск в интернете'), 'action_new_tab': ('New tab', 'Новая вкладка'), 'action_close_tab': ('Close tab', 'Закрыть вкладку'), 'action_switch_tab': ('Switch tab', 'Переключить вкладку'), 'action_tab_grid': ('Grid view', 'Сетка'), 'action_tab_list': ('List view', 'Список'), 'action_close_all_tabs': ('Close all tabs', 'Закрыть все вкладки'), 'action_undo_close_tab': ('Undo close tab', 'Отменить закрытие вкладки'), 'action_restore_tab': ('Restore tab', 'Восстановить вкладку'), 'action_pin_site': ('Pin site', 'Закрепить сайт'), 'action_unpin_site': ('Unpin site', 'Открепить сайт'), 'action_remove_pin': ('Remove pin', 'Удалить закрепление'), 'action_add_pin': ('Add pin', 'Добавить закрепление'), 'action_open_pinned': ('Open pinned site', 'Открыть закреплённый сайт'), 'action_open_history': ('Open history', 'Открыть историю'), 'action_delete_history': ('Delete history entry', 'Удалить запись истории'), 'action_clear_history_all': ('Clear all history', 'Очистить всю историю'), 'action_open_search_history': ('Open search history', 'Открыть историю поиска'), 'action_delete_search_history': ('Delete search history', 'Удалить историю поиска'), 'action_clear_search_history': ('Clear search history', 'Очистить историю поиска'), 'action_open_suggestion': ('Open suggestion', 'Открыть подсказку'), 'action_clear_input': ('Clear input', 'Очистить ввод'), 'action_search_for': ('Search for', 'Искать'), 'action_open_address': ('Open address', 'Открыть адрес'), 'action_edit_address': ('Edit address', 'Изменить адрес'), 'action_copy_address': ('Copy address', 'Копировать адрес'), 'action_share_address': ('Share address', 'Поделиться адресом'), 'action_reload_address': ('Reload address', 'Перезагрузить адрес'), 'action_stop_loading': ('Stop loading', 'Остановить загрузку'), 'action_go_back': ('Go back', 'Назад'), 'action_go_forward': ('Go forward', 'Вперёд'), 'action_go_home': ('Go home', 'На главную'), 'action_show_menu': ('Show menu', 'Показать меню'), 'action_hide_menu': ('Hide menu', 'Скрыть меню'), 'action_show_tabs': ('Show tabs', 'Показать вкладки'), 'action_hide_tabs': ('Hide tabs', 'Скрыть вкладки'), 'action_show_devtools': ('Show DevTools', 'Показать DevTools'), 'action_hide_devtools': ('Hide DevTools', 'Скрыть DevTools'), 'action_resize_devtools': ('Resize DevTools', 'Изменить размер DevTools'), 'action_opacity_devtools': ('DevTools opacity', 'Прозрачность DevTools'), 'action_clear_console': ('Clear console', 'Очистить консоль'), 'action_run_js': ('Run JavaScript', 'Запустить JavaScript'), 'action_console_history': ('Console history', 'История консоли'), 'action_attach_script': ('Attach script', 'Прикрепить скрипт'), 'action_console_details': ('Console details', 'Детали консоли'), 'action_filter_errors': ('Filter errors', 'Фильтр ошибок'), 'action_filter_warnings': ('Filter warnings', 'Фильтр предупреждений'), 'action_filter_info': ('Filter info', 'Фильтр информации'), 'action_filter_logs': ('Filter logs', 'Фильтр журналов'), 'action_pick_element': ('Pick element', 'Выбрать элемент'), 'action_search_css': ('Search CSS', 'Поиск CSS'), 'action_edit_html': ('Edit HTML', 'Изменить HTML'), 'action_edit_style': ('Edit style', 'Изменить стиль'), 'action_delete_node': ('Delete node', 'Удалить узел'), 'action_hide_node': ('Hide node', 'Скрыть узел'), 'action_unhide_node': ('Unhide node', 'Показать узел'), 'action_highlight_node': ('Highlight node', 'Подсветить узел'), 'action_scroll_node': ('Scroll to node', 'Прокрутить к узлу'), 'action_save_dom': ('Save DOM', 'Сохранить DOM'), 'action_save_html': ('Save HTML', 'Сохранить HTML'), 'action_block_element_confirm': ('Confirm block element', 'Подтвердить блокировку элемента'), 'action_add_script': ('Add script', 'Добавить скрипт'), 'action_edit_script': ('Edit script', 'Изменить скрипт'), 'action_delete_script': ('Delete script', 'Удалить скрипт'), 'action_import_script': ('Import script', 'Импортировать скрипт'), 'action_run_script': ('Run script', 'Запустить скрипт'), 'action_auto_inject': ('Auto-inject', 'Автовнедрение'), 'action_inject_start': ('Inject on start', 'Внедрять при начале'), 'action_inject_finish': ('Inject on finish', 'Внедрять при завершении'), 'action_eruda_on': ('Eruda ON', 'Eruda ВКЛ'), 'action_eruda_off': ('Eruda OFF', 'Eruda ВЫКЛ'), 'action_network_pause': ('Pause capture', 'Приостановить захват'), 'action_network_resume': ('Resume capture', 'Возобновить захват'), 'action_network_clear': ('Clear capture', 'Очистить захват'), 'action_network_filter': ('Filter network', 'Фильтр сети'), 'action_network_details': ('Request details', 'Детали запроса'), 'action_network_export': ('Export network', 'Экспорт сети'), 'action_network_frames': ('WebSocket frames', 'Кадры WebSocket'), 'action_network_har': ('Export HAR', 'Экспорт HAR'), 'action_storage_refresh': ('Refresh storage', 'Обновить хранилище'), 'action_storage_add': ('Add entry', 'Добавить запись'), 'action_storage_edit': ('Edit entry', 'Изменить запись'), 'action_storage_delete': ('Delete entry', 'Удалить запись'), 'action_storage_clear': ('Clear storage', 'Очистить хранилище'), 'action_override_add': ('Add override', 'Добавить переопределение'), 'action_override_edit': ('Edit override', 'Изменить переопределение'), 'action_override_delete': ('Delete override', 'Удалить переопределение'), 'action_override_apply': ('Apply override', 'Применить переопределение'), 'action_override_test': ('Test match', 'Проверить совпадение'), 'action_override_reload': ('Reload page', 'Перезагрузить страницу'), 'action_override_up': ('Move up', 'Вверх'), 'action_override_down': ('Move down', 'Вниз'), 'action_override_import': ('Import local file', 'Импорт локального файла'), 'action_workbench_new': ('New request', 'Новый запрос'), 'action_workbench_send': ('Send request', 'Отправить запрос'), 'action_workbench_cancel': ('Cancel request', 'Отменить запрос'), 'action_workbench_save': ('Save request', 'Сохранить запрос'), 'action_workbench_close': ('Close request', 'Закрыть запрос'), 'action_workbench_import': ('Import cURL', 'Импорт cURL'), 'action_workbench_export': ('Copy cURL', 'Копировать cURL'), 'action_workbench_library': ('Library', 'Библиотека'), 'action_workbench_collections': ('Collections', 'Коллекции'), 'action_workbench_environments': ('Environments', 'Окружения'), 'action_workbench_history': ('History', 'История'), 'action_workbench_saved': ('Saved requests', 'Сохранённые запросы'), 'action_workbench_preview': ('Preview', 'Предпросмотр'), 'action_workbench_data': ('Data', 'Данные'), 'action_workbench_headers': ('Headers', 'Заголовки'), 'action_workbench_cookies': ('Cookies', 'Cookie'), 'action_workbench_exchange': ('Exchange', 'Обмен'), 'action_workbench_body': ('Body', 'Тело'), 'action_workbench_raw': ('Raw', 'Исходный текст'), 'action_workbench_formatted': ('Formatted', 'Форматировано'), 'action_workbench_find': ('Find in body', 'Поиск в теле'), 'action_workbench_wrap': ('Wrap lines', 'Перенос строк'), 'action_workbench_lines': ('Line numbers', 'Номера строк'), 'action_workbench_syntax': ('Syntax', 'Синтаксис'), 'action_workbench_large': ('Open large preview', 'Открыть большой предпросмотр'), 'action_workbench_save_file': ('Save file', 'Сохранить файл'), 'action_workbench_save_partial': ('Save partial file', 'Сохранить частичный файл'), 'action_workbench_open_with': ('Open with another app', 'Открыть в другом приложении'), 'action_workbench_copy_fragment': ('Copy current fragment', 'Копировать текущий фрагмент'), 'action_workbench_refetch': ('Refetch', 'Получить заново'), 'action_workbench_clear_history': ('Clear history', 'Очистить историю'), 'action_workbench_clear_cookies': ('Clear API cookies', 'Очистить cookie API'), 'action_workbench_add_header': ('Add header', 'Добавить заголовок'), 'action_workbench_delete_header': ('Delete header', 'Удалить заголовок'), 'action_workbench_add_parameter': ('Add parameter', 'Добавить параметр'), 'action_workbench_delete_parameter': ('Delete parameter', 'Удалить параметр'), 'action_workbench_attach_file': ('Attach file', 'Прикрепить файл'), 'action_workbench_auth': ('Authentication', 'Аутентификация'), 'action_workbench_options': ('Options', 'Параметры'), 'action_workbench_variables': ('Variables', 'Переменные'), 'action_workbench_collection': ('Collection', 'Коллекция'), 'action_workbench_environment': ('Environment', 'Окружение'), 'action_workbench_request': ('Request', 'Запрос'), 'action_workbench_response': ('Response', 'Ответ'), 'action_workbench_library_open': ('Open library', 'Открыть библиотеку'), 'action_workbench_library_close': ('Close library', 'Закрыть библиотеку'), 'action_workbench_library_add': ('Add to library', 'Добавить в библиотеку'), 'action_workbench_library_delete': ('Delete from library', 'Удалить из библиотеки'), 'action_workbench_library_copy': ('Copy into project', 'Копировать в проект'), 'action_workbench_library_save': ('Save to library', 'Сохранить в библиотеку'), 'action_workbench_library_import': ('Import to library', 'Импортировать в библиотеку'), 'action_workbench_library_export': ('Export from library', 'Экспортировать из библиотеки'), 'action_workbench_library_refresh': ('Refresh library', 'Обновить библиотеку'), 'action_workbench_library_clear': ('Clear library', 'Очистить библиотеку'), 'action_workbench_library_reset': ('Reset library', 'Сбросить библиотеку'), 'action_workbench_library_restore': ('Restore library', 'Восстановить библиотеку'), 'action_workbench_library_backup': ('Backup library', 'Резервная копия библиотеки'), 'action_workbench_library_sync': ('Sync library', 'Синхронизировать библиотеку'), 'action_workbench_library_share': ('Share library', 'Поделиться библиотекой'), 'action_workbench_library_copy_link': ('Copy library link', 'Копировать ссылку библиотеки'), 'action_workbench_library_open_link': ('Open library link', 'Открыть ссылку библиотеки'), 'action_workbench_library_import_link': ('Import library link', 'Импортировать ссылку библиотеки'), 'action_workbench_library_export_link': ('Export library link', 'Экспортировать ссылку библиотеки'), 'action_workbench_library_delete_link': ('Delete library link', 'Удалить ссылку библиотеки'), 'action_workbench_library_rename': ('Rename library', 'Переименовать библиотеку'), 'action_workbench_library_duplicate': ('Duplicate library', 'Дублировать библиотеку'), 'action_workbench_library_move': ('Move library', 'Переместить библиотеку'), 'action_workbench_library_sort': ('Sort library', 'Сортировать библиотеку'), 'action_workbench_library_filter': ('Filter library', 'Фильтр библиотеки'), 'action_workbench_library_search': ('Search library', 'Поиск библиотеки'), 'action_workbench_library_select': ('Select library', 'Выбрать библиотеку'), 'action_workbench_library_change': ('Change library', 'Изменить библиотеку'), 'action_workbench_library_choose': ('Choose library', 'Выбрать библиотеку'), 'action_workbench_library_preview': ('Preview library', 'Предпросмотр библиотеки'), 'action_workbench_library_send': ('Send library', 'Отправить библиотеку'), 'action_workbench_library_pause': ('Pause library', 'Приостановить библиотеку'), 'action_workbench_library_resume': ('Resume library', 'Возобновить библиотеку'), 'action_workbench_library_stop': ('Stop library', 'Остановить библиотеку'), 'action_workbench_library_run': ('Run library', 'Запустить библиотеку'), 'action_workbench_library_attach': ('Attach library', 'Прикрепить библиотеку'), 'action_workbench_library_paste': ('Paste library', 'Вставить библиотеку'), 'action_workbench_library_clipboard': ('Library clipboard', 'Буфер библиотеки'), 'action_workbench_library_url': ('Library URL', 'URL библиотеки'), 'action_workbench_library_name': ('Library name', 'Название библиотеки'), 'action_workbench_library_value': ('Library value', 'Значение библиотеки'), 'action_workbench_library_key': ('Library key', 'Ключ библиотеки'), 'action_workbench_library_type': ('Library type', 'Тип библиотеки'), 'action_workbench_library_status': ('Library status', 'Статус библиотеки'), 'action_workbench_library_size': ('Library size', 'Размер библиотеки'), 'action_workbench_library_time': ('Library time', 'Время библиотеки'), 'action_workbench_library_path': ('Library path', 'Путь библиотеки'), 'action_workbench_library_host': ('Library host', 'Хост библиотеки'), 'action_workbench_library_domain': ('Library domain', 'Домен библиотеки'), 'action_workbench_library_origin': ('Library origin', 'Источник библиотеки'), 'action_workbench_library_port': ('Library port', 'Порт библиотеки'), 'action_workbench_library_scheme': ('Library scheme', 'Схема библиотеки'), 'action_workbench_library_method': ('Library method', 'Метод библиотеки'), 'action_workbench_library_headers': ('Library headers', 'Заголовки библиотеки'), 'action_workbench_library_body': ('Library body', 'Тело библиотеки'), 'action_workbench_library_query': ('Library query', 'Запрос библиотеки'), 'action_workbench_library_response': ('Library response', 'Ответ библиотеки'), 'action_workbench_library_request': ('Library request', 'Запрос библиотеки'), 'action_workbench_library_file': ('Library file', 'Файл библиотеки'), 'action_workbench_library_folder': ('Library folder', 'Папка библиотеки'), 'action_workbench_library_format': ('Library format', 'Формат библиотеки'), 'action_workbench_library_language': ('Library language', 'Язык библиотеки'), 'action_workbench_library_theme': ('Library theme', 'Тема библиотеки'), 'action_workbench_library_engine': ('Library engine', 'Движок библиотеки'), 'action_workbench_library_start_page': ('Library start page', 'Стартовая страница библиотеки'), 'action_workbench_library_custom_url': ('Library custom URL', 'Пользовательский URL библиотеки'), 'action_workbench_library_text_zoom': ('Library text zoom', 'Масштаб текста библиотеки'), 'action_workbench_library_custom_headers': ('Library custom headers', 'Пользовательские заголовки библиотеки'), 'action_workbench_library_user_agent': ('Library User-Agent', 'User-Agent библиотеки'), 'action_workbench_library_certificate': ('Library certificate', 'Сертификат библиотеки'), 'action_workbench_library_page_info': ('Library page info', 'Информация о странице библиотеки'), 'action_workbench_library_blocked': ('Library blocked requests', 'Заблокированные запросы библиотеки'), 'action_workbench_library_shortcuts': ('Library shortcuts', 'Ярлыки библиотеки'), 'action_workbench_library_tabs': ('Library tabs', 'Вкладки библиотеки'), 'action_workbench_library_history': ('Library history', 'История библиотеки'), 'action_workbench_library_settings': ('Library settings', 'Настройки библиотеки'), 'action_workbench_library_tools': ('Library tools', 'Инструменты библиотеки'), 'action_workbench_library_network': ('Library network', 'Сеть библиотеки'), 'action_workbench_library_storage': ('Library storage', 'Хранилище библиотеки'), 'action_workbench_library_overrides': ('Library overrides', 'Переопределения библиотеки'), 'action_workbench_library_workbench': ('Library workbench', 'Рабочая область библиотеки'), 'action_workbench_library_console': ('Library console', 'Консоль библиотеки'), 'action_workbench_library_elements': ('Library elements', 'Элементы библиотеки'), 'action_workbench_library_injector': ('Library injector', 'Инжектор библиотеки'), 'action_workbench_library_eruda': ('Library Eruda', 'Eruda библиотеки'), 'action_workbench_library_about': ('Library about', 'О библиотеке'), 'action_workbench_library_license': ('Library license', 'Лицензия библиотеки'), 'action_workbench_library_contact': ('Library contact', 'Контакт библиотеки'), 'action_workbench_library_report': ('Library report', 'Отчёт библиотеки'), 'action_workbench_library_welcome': ('Library welcome', 'Приветствие библиотеки'), 'action_workbench_library_setup': ('Library setup', 'Настройка библиотеки'), 'action_workbench_library_summary': ('Library summary', 'Сводка библиотеки'), 'action_workbench_library_coach': ('Library coach', 'Подсказка библиотеки'), 'action_workbench_library_find': ('Library find', 'Поиск библиотеки'), 'action_workbench_library_save_page': ('Library save page', 'Сохранить страницу библиотеки'), 'action_workbench_library_downloads': ('Library downloads', 'Загрузки библиотеки'), 'action_workbench_library_media': ('Library media', 'Медиа библиотеки'),
}
entries.update(extra)
# Keep a focused catalogue; the generated aliases for repeated actions are not UI keys.
keep = {}
for prefix, maximum in [('common', 110), ('dialog', 35), ('action', 30), ('cookie', 35)]:
    selected = [k for k in entries if k.startswith(prefix+'_')][:maximum]
    keep[prefix] = set(selected)
keep['common'].update({'common_allow','common_deny','common_expired','common_message','common_no_results','common_send','common_pause','common_resume','common_stop','common_recent','common_repeat','common_run','common_attach','common_paste','common_clipboard','common_text_copied','common_link_copied','common_image_copied','common_undo','common_download_started','common_download_failed','common_permission_message','common_location','common_camera','common_microphone','common_protected_media','common_other','common_not_supported','common_restarting','common_wait','common_dismiss','common_continue_anyway','common_return','common_exit_app','common_back_to_exit','common_low_memory','common_page_error','common_page_error_hint','common_page_crashed','common_page_killed','common_reload_page','common_provider_missing','common_provider_info','common_clear_cache','common_provider_settings','common_popup_blocked','common_external_title','common_external_message','common_before_unload','common_leave','common_stay','common_open_external','common_open_new_tab','common_copy_link','common_copy_image_link','common_copy_text','common_show_full_url','common_hide_full_url','common_download_link','common_download_image','common_save_image','common_inspect','common_link','common_image','common_selection','common_no_webview','common_not_https','common_certificate_unavailable','common_warning_ignored','common_ssl_expired','common_ssl_not_yet_valid','common_ssl_untrusted','common_ssl_id_mismatch','common_ssl_date_invalid','common_ssl_invalid','common_ssl_unknown','common_hsts','common_safe_malware','common_safe_phishing','common_safe_unwanted','common_safe_billing','common_safe_unknown','common_safe_title','common_safe_visit','common_go_back','common_ssl_title','common_ssl_proceed','common_page_info','common_certificate','common_secure_valid','common_user_agent','common_issued_to','common_issued_by','common_valid_from','common_valid_until','common_fingerprint','common_protocol','common_title_url','common_desktop','common_cookies','common_javascript','common_enabled_disabled','common_site_permissions','common_permission_count','common_clear_permissions','common_permission_cleared','common_http_auth','common_client_cert','common_geolocation','common_no_client_cert','common_choose_client_cert','common_permission_site','common_file_chooser','common_media_play','common_media_pause','common_media_next','common_media_previous','common_media_notification','common_media_channel','common_screenshot_saved','common_shortcut_created','common_shortcut_unsupported','common_print','common_print_unavailable','common_save_page','common_save_screenshot','common_screenshot','common_downloads','common_pictures','common_reload_clear','common_site_data_cleared','common_history_cleared','common_browsing_data_cleared','common_data_reset','common_cache_size','common_cache_size_value','common_clear_history','common_clear_browsing','common_clear_all_data','common_clear_confirm','common_reset_explanation','common_clear_browsing_explanation','common_clear_history_explanation','common_no_email','common_share_diagnostics','common_report_bug','common_about_tagline','common_about_oss','common_about_repo','common_about_contact','common_tab_closed','common_in_memory','common_memory','common_close_tab','common_new_tab','common_tab','common_tabs','common_session','common_today','common_yesterday','common_minutes','common_seconds','common_bytes','common_unknown_size','common_truncated','common_limited','common_from_cache','common_cached','common_metadata_only','common_no_data','common_enter','common_browse','common_start','common_finish','common_install','common_uninstall','common_reinstall','common_update_available','common_connection','common_network','common_console','common_elements','common_tools','common_storage','common_history','common_settings','common_about','common_information','common_page','common_browser','common_privacy','common_security','common_appearance','common_developer','common_data','common_shortcuts'})
for k in list(entries):
    prefix = k.split('_', 1)[0]
    if prefix in keep and k not in keep[prefix]: del entries[k]
    if k.startswith('aw_request_') and k not in {'aw_request_failed','aw_request_cancelled','aw_request_interrupted','aw_request_partial','aw_request_tab','aw_request_options','aw_request_body','aw_request_headers','aw_request_cookies_hint','aw_request_security_hint','aw_request_saved','aw_request_deleted','aw_request_loaded','aw_request_name_required','aw_request_complete','aw_request_running','aw_request_idle','aw_request_stop','aw_request_retry','aw_request_duplicate','aw_request_open','aw_request_close','aw_request_rename','aw_request_dirty','aw_request_method_custom','aw_request_body_type','aw_request_auth_type','aw_request_cookie_clear','aw_request_cookie_count'}: del entries[k]
# Resource names cannot collide with Android built-ins or have invalid chars.
for key in list(entries):
    if not key.replace('_','').isalnum(): raise ValueError(key)

def write(folder, index):
    path = base / folder / 'strings.xml'; path.parent.mkdir(parents=True, exist_ok=True)
    ET.register_namespace('tools', 'http://schemas.android.com/tools')
    root = ET.Element('resources', {'{http://schemas.android.com/tools}ignore': 'MissingTranslation'} if index == 0 else {})
    for key, value in entries.items():
        text = value[index].replace("'", "\\'").replace('"', '\\"')
        ET.SubElement(root, 'string', name=key).text = text
    ET.indent(root, space='    ')
    ET.ElementTree(root).write(path, encoding='utf-8', xml_declaration=True)
    print(folder, len(entries))
write('values', 0); write('values-ru', 1)
for locale in ['de','es','fr','hi','it','ja','ko','pl','pt-rBR','uk','zh']:
    path = base / ('values-'+locale) / 'strings.xml'; path.parent.mkdir(parents=True, exist_ok=True)
    root = ET.Element('resources'); ET.SubElement(root,'string',name='app_name').text='DevSurf'; ET.SubElement(root,'string',name='settings_title').text={'de':'Einstellungen','es':'Ajustes','fr':'Paramètres','hi':'सेटिंग्स','it':'Impostazioni','ja':'設定','ko':'설정','pl':'Ustawienia','pt-rBR':'Configurações','uk':'Налаштування','zh':'设置'}[locale]
    ET.indent(root, space='    '); ET.ElementTree(root).write(path,encoding='utf-8',xml_declaration=True)
