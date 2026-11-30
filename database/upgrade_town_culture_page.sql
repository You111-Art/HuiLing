CREATE TABLE IF NOT EXISTS town_culture_page (
  id TINYINT PRIMARY KEY,
  pageTitle VARCHAR(200) NOT NULL DEFAULT '乡镇风采',
  searchHint VARCHAR(200) NOT NULL DEFAULT '搜索乡镇、景点、特产...',
  townTab VARCHAR(200) NOT NULL DEFAULT '乡镇介绍',
  townTitle VARCHAR(200) NOT NULL DEFAULT '乡镇风貌',
  townIntro VARCHAR(200) NOT NULL DEFAULT '探索美丽乡镇，感受乡村魅力',
  attractionTab VARCHAR(200) NOT NULL DEFAULT '景点推荐',
  attractionTitle VARCHAR(200) NOT NULL DEFAULT '景点推荐',
  attractionIntro VARCHAR(200) NOT NULL DEFAULT '发现美丽景点，享受自然风光',
  specialtyTab VARCHAR(200) NOT NULL DEFAULT '特产展示',
  specialtyTitle VARCHAR(200) NOT NULL DEFAULT '特产展示',
  specialtyIntro VARCHAR(200) NOT NULL DEFAULT '品味地方特色，体验乡土文化'
);
INSERT IGNORE INTO town_culture_page (id) VALUES (1);
