package com.meenavan.tidecast.ui

import com.meenavan.tidecast.data.AppLanguage

fun tr(lang: AppLanguage, ta: String, en: String): String =
    if (lang == AppLanguage.TAMIL) ta else en
