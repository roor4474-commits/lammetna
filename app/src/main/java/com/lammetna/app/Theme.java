package com.lammetna.app;

/* the theme tokens: every colour a screen uses comes from one row here */
final class Theme {
  static final String[][] ALL = {
    // id, label, background, card, text, muted, accent, on-accent, header, header-text, danger, alt, warn, slate
    {"pastel", "كريمي باستيل", "#fbf3e6", "#fffdf8", "#4a3142", "#7d6675", "#a8506b", "#ffffff", "#6d3550", "#ffe3a3", "#d6453d", "#8a63c9", "#e9801f", "#3d3443"},
    {"sky", "أبيض وأزرق", "#eef5fb", "#ffffff", "#1d2b3a", "#5d6f82", "#2f6fb0", "#ffffff", "#1f4e7f", "#ffd76a", "#d6453d", "#7c5cc4", "#e9801f", "#2b3a4c"},
    {"green", "أخضر", "#f8f3e6", "#fffdf6", "#1f2f26", "#647468", "#2b9447", "#ffffff", "#23503a", "#ffd45c", "#d93f37", "#8257c8", "#ea7d14", "#313b45"},
    {"violet", "بنفسجي وأسود", "#0c0a12", "#1a1626", "#efeafc", "#a89fc2", "#8a55f0", "#ffffff", "#2a1d4d", "#ffd76a", "#d9485a", "#5b6ee0", "#d9781f", "#2d2840"},
    {"gold", "أصفر وأسود", "#0d0d0b", "#1b1a15", "#f8f3df", "#b4ac8d", "#a8820a", "#ffffff", "#2b2608", "#f5c518", "#c9433b", "#7b5cb8", "#c66d12", "#33312a"},
    {"clay", "كريمي وطابوقي", "#f6efe2", "#fffaf0", "#35302a", "#6f675c", "#a9512f", "#ffffff", "#7a3a22", "#ffd98a", "#c23a2f", "#7f5ba8", "#d97a1a", "#3f3933"},
    {"gahwa", "گهوة بغدادية", "#f3e3c8", "#fff8ea", "#3b2414", "#76563c", "#8c3b1e", "#ffffff", "#4a2a17", "#f7c766", "#b8342a", "#7d5596", "#c9731a", "#3b2c22"},
    {"ramadan", "سهرة رمضان", "#101236", "#1c1f4d", "#fdf3d6", "#b9b4dc", "#c98a1c", "#ffffff", "#262a66", "#f7c766", "#cf4a55", "#7d63d6", "#d9781f", "#33376e"},
    {"night", "ليلي تركواز", "#0b1622", "#132334", "#e6f1fb", "#93aac0", "#17917f", "#ffffff", "#0f3a45", "#ffd45c", "#d0474a", "#6d5bd0", "#d9781f", "#26384c"},
    {"royal", "ملكي (جائزة الرحلة)", "#1a1038", "#2a1b55", "#fff6d8", "#c2b4e8", "#b98a1f", "#ffffff", "#3a2474", "#f5c955", "#cf4a62", "#7a58d6", "#d9781f", "#3b2c6e"}
  };
  static boolean dark(String id) { return java.util.Arrays.asList("violet", "gold", "night", "ramadan", "royal").contains(id); }
}
