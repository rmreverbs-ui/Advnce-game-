extends Node

const SAVE_PATH := "user://mathra_save.cfg"
const TOTAL_LEVELS := 10
const DAILY_COOLDOWN_SEC := 86400.0
const DAILY_RESET_SEC := 172800.0

signal progress_updated

var unlocked_level: int = 1
var current_level: int = 1
var total_coins: int = 0
var level_stars: Dictionary = {}
var level_best_scores: Dictionary = {}
var music_volume: float = 0.7
var sfx_volume: float = 0.85

var last_daily_claim_ts: float = 0.0
var daily_streak_day: int = 0
var shield_count: int = 0
var boots_count: int = 0
var magnet_count: int = 0

const DAILY_TIERS := [
	{"day": 1, "coins": 25, "powerup": "shield", "count": 1, "label": "+25 Coins & 1x Leaf Shield"},
	{"day": 2, "coins": 40, "powerup": "boots", "count": 1, "label": "+40 Coins & 1x Wind Boots"},
	{"day": 3, "coins": 60, "powerup": "magnet", "count": 1, "label": "+60 Coins & 1x Coin Magnet"},
	{"day": 4, "coins": 75, "powerup": "shield", "count": 2, "label": "+75 Coins & 2x Leaf Shields"},
	{"day": 5, "coins": 100, "powerup": "boots", "count": 2, "label": "+100 Coins & 2x Wind Boots"},
	{"day": 6, "coins": 125, "powerup": "magnet", "count": 2, "label": "+125 Coins & 2x Coin Magnets"},
	{"day": 7, "coins": 200, "powerup": "all", "count": 1, "label": "+200 Coins & All 3 Power-Ups!"}
]

const LEVEL_METADATA := [
	{"name": "Sunny Glade", "sky_top": Color(0.34, 0.80, 0.95), "sky_bottom": Color(0.85, 0.97, 0.82), "grass": Color(0.35, 0.84, 0.32)},
	{"name": "Whispering Woods", "sky_top": Color(0.31, 0.70, 0.91), "sky_bottom": Color(0.77, 0.95, 0.88), "grass": Color(0.28, 0.79, 0.48)},
	{"name": "Mossy Bridges", "sky_top": Color(0.39, 0.71, 0.96), "sky_bottom": Color(0.88, 0.96, 0.77), "grass": Color(0.42, 0.82, 0.29)},
	{"name": "Firefly Hollow", "sky_top": Color(0.17, 0.42, 0.69), "sky_bottom": Color(0.51, 0.90, 0.85), "grass": Color(0.22, 0.83, 0.60)},
	{"name": "Amber Canopy", "sky_top": Color(1.00, 0.60, 0.38), "sky_bottom": Color(1.00, 0.90, 0.62), "grass": Color(0.65, 0.81, 0.22)},
	{"name": "Misty Brook", "sky_top": Color(0.30, 0.63, 0.69), "sky_bottom": Color(0.77, 0.88, 0.90), "grass": Color(0.31, 0.83, 0.64)},
	{"name": "Twilight Grove", "sky_top": Color(0.29, 0.25, 0.56), "sky_bottom": Color(0.61, 0.49, 0.89), "grass": Color(0.36, 0.88, 0.72)},
	{"name": "Crystal Thicket", "sky_top": Color(0.12, 0.53, 0.90), "sky_bottom": Color(0.70, 0.90, 0.99), "grass": Color(0.15, 0.88, 0.72)},
	{"name": "Starlight Clearing", "sky_top": Color(0.11, 0.17, 0.37), "sky_bottom": Color(0.36, 0.42, 0.75), "grass": Color(0.26, 0.90, 0.58)},
	{"name": "Elder Tree Summit", "sky_top": Color(0.24, 0.12, 0.48), "sky_bottom": Color(1.00, 0.72, 0.45), "grass": Color(0.41, 0.94, 0.68)}
]

func _ready() -> void:
	load_progress()

func get_level_meta(level_num: int) -> Dictionary:
	var idx: int = clampi(level_num - 1, 0, LEVEL_METADATA.size() - 1)
	return LEVEL_METADATA[idx]

func get_total_stars() -> int:
	var sum := 0
	for k in level_stars.keys():
		sum += int(level_stars[k])
	return sum

func evaluate_daily_reward(now_sec: float = -1.0) -> Dictionary:
	var now := now_sec if now_sec >= 0.0 else Time.get_unix_time_from_system()
	if last_daily_claim_ts <= 0.0:
		return {"claimable": true, "day": 1, "tier": DAILY_TIERS[0], "remaining": 0.0}
	var elapsed := maxf(0.0, now - last_daily_claim_ts)
	if elapsed >= DAILY_COOLDOWN_SEC:
		var next_day := 1 if (elapsed >= DAILY_RESET_SEC or daily_streak_day <= 0) else ((daily_streak_day % 7) + 1)
		return {"claimable": true, "day": next_day, "tier": DAILY_TIERS[next_day - 1], "remaining": 0.0}
	var upcoming := 1 if daily_streak_day <= 0 else ((daily_streak_day % 7) + 1)
	return {
		"claimable": false,
		"day": upcoming,
		"tier": DAILY_TIERS[upcoming - 1],
		"remaining": DAILY_COOLDOWN_SEC - elapsed
	}

func claim_daily_reward(now_sec: float = -1.0) -> Dictionary:
	var now := now_sec if now_sec >= 0.0 else Time.get_unix_time_from_system()
	var status := evaluate_daily_reward(now)
	if not status["claimable"]:
		return {}
	var tier: Dictionary = status["tier"]
	last_daily_claim_ts = now
	daily_streak_day = int(tier["day"])
	total_coins += int(tier["coins"])
	var ptype: String = tier["powerup"]
	var cnt: int = int(tier["count"])
	if ptype == "shield" or ptype == "all":
		shield_count += cnt
	if ptype == "boots" or ptype == "all":
		boots_count += cnt
	if ptype == "magnet" or ptype == "all":
		magnet_count += cnt
	save_progress()
	progress_updated.emit()
	return tier

func consume_powerup(ptype: String) -> bool:
	match ptype:
		"shield":
			if shield_count <= 0: return false
			shield_count -= 1
		"boots":
			if boots_count <= 0: return false
			boots_count -= 1
		"magnet":
			if magnet_count <= 0: return false
			magnet_count -= 1
		_:
			return false
	save_progress()
	progress_updated.emit()
	return true

func record_level_complete(level_num: int, stars_earned: int, score: int, coins_gained: int) -> void:
	unlocked_level = maxi(unlocked_level, mini(level_num + 1, TOTAL_LEVELS))
	var prev_stars := int(level_stars.get(level_num, 0))
	level_stars[level_num] = maxi(prev_stars, clampi(stars_earned, 1, 3))
	var prev_score := int(level_best_scores.get(level_num, 0))
	level_best_scores[level_num] = maxi(prev_score, score)
	total_coins += coins_gained
	save_progress()
	progress_updated.emit()

func save_progress() -> void:
	var cfg := ConfigFile.new()
	cfg.set_value("progress", "unlocked_level", unlocked_level)
	cfg.set_value("progress", "total_coins", total_coins)
	cfg.set_value("progress", "level_stars", level_stars)
	cfg.set_value("progress", "level_best_scores", level_best_scores)
	cfg.set_value("audio", "music_volume", music_volume)
	cfg.set_value("audio", "sfx_volume", sfx_volume)
	cfg.set_value("daily", "last_claim_ts", last_daily_claim_ts)
	cfg.set_value("daily", "streak_day", daily_streak_day)
	cfg.set_value("powerups", "shield", shield_count)
	cfg.set_value("powerups", "boots", boots_count)
	cfg.set_value("powerups", "magnet", magnet_count)
	cfg.save(SAVE_PATH)

func load_progress() -> void:
	var cfg := ConfigFile.new()
	if cfg.load(SAVE_PATH) == OK:
		unlocked_level = clampi(int(cfg.get_value("progress", "unlocked_level", 1)), 1, TOTAL_LEVELS)
		total_coins = maxi(0, int(cfg.get_value("progress", "total_coins", 0)))
		level_stars = cfg.get_value("progress", "level_stars", {})
		level_best_scores = cfg.get_value("progress", "level_best_scores", {})
		music_volume = clampf(float(cfg.get_value("audio", "music_volume", 0.7)), 0.0, 1.0)
		sfx_volume = clampf(float(cfg.get_value("audio", "sfx_volume", 0.85)), 0.0, 1.0)
		last_daily_claim_ts = maxf(0.0, float(cfg.get_value("daily", "last_claim_ts", 0.0)))
		daily_streak_day = clampi(int(cfg.get_value("daily", "streak_day", 0)), 0, 7)
		shield_count = maxi(0, int(cfg.get_value("powerups", "shield", 0)))
		boots_count = maxi(0, int(cfg.get_value("powerups", "boots", 0)))
		magnet_count = maxi(0, int(cfg.get_value("powerups", "magnet", 0)))

func reset_progress() -> void:
	unlocked_level = 1
	total_coins = 0
	level_stars.clear()
	level_best_scores.clear()
	last_daily_claim_ts = 0.0
	daily_streak_day = 0
	shield_count = 0
	boots_count = 0
	magnet_count = 0
	save_progress()
	progress_updated.emit()
