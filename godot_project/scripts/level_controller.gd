extends Node2D

const PLAYER_SCENE := preload("res://scenes/player.tscn")
const SLIME_SCENE := preload("res://scenes/slime_enemy.tscn")
const COLLECTIBLE_SCENE := preload("res://scenes/collectible.tscn")
const CHECKPOINT_SCENE := preload("res://scenes/checkpoint.tscn")
const MOVING_PLAT_SCENE := preload("res://scenes/moving_platform.tscn")
const EXIT_SCENE := preload("res://scenes/level_exit.tscn")
const HAZARD_SCRIPT := preload("res://scripts/hazard_obstacle.gd")

@onready var parallax_bg: ParallaxBackground = $ParallaxBackground
@onready var world_container: Node2D = $WorldContainer
@onready var hud: CanvasLayer = $HUD

var player: CharacterBody2D
var camera: Camera2D
var coins: int = 0
var stars: int = 0
var score: int = 0

func _ready() -> void:
	_build_level(GameManager.current_level)

func _process(delta: float) -> void:
	if player != null and player.magnet_timer > 0.0:
		for node in world_container.get_children():
			if node.has_signal("collected"):
				var dist: float = player.global_position.distance_to(node.global_position)
				if dist < 260.0 and dist > 2.0:
					node.global_position = node.global_position.move_toward(player.global_position, 520.0 * delta)

func _build_level(level_num: int) -> void:
	for child in world_container.get_children():
		child.queue_free()

	coins = 0
	stars = 0
	score = 0

	var meta := GameManager.get_level_meta(level_num)
	var grass_col: Color = meta["grass"]
	var bg_node := parallax_bg.get_node("ParallaxLayer/ParallaxForest")
	bg_node.sky_top = meta["sky_top"]
	bg_node.sky_bottom = meta["sky_bottom"]
	bg_node.tree_color = grass_col.darkened(0.25)
	bg_node.queue_redraw()

	# Spawn starting meadow
	_add_grass_platform(0.0, 580.0, 440.0, 260.0, grass_col)
	_add_coin_arc(160.0, 520.0, 3)

	var cursor_x := 440.0
	var current_y := 580.0
	var segments := 5 + (level_num / 2)
	var slime_speed := 68.0 + float(level_num - 1) * 10.0

	for seg in range(segments):
		var style := (seg + level_num) % 4
		match style:
			0:
				var bridge_w := 150.0
				_add_water_hazard(cursor_x + bridge_w * 0.5, current_y + 120.0, bridge_w)
				_add_moving_or_bridge(cursor_x + bridge_w * 0.5, current_y + 16.0, Vector2.ZERO, 0.0, Vector2(bridge_w - 16.0, 22.0), true)
				_add_coin_arc(cursor_x + 30.0, current_y - 55.0, 3)
				cursor_x += bridge_w

				var plat_w := 340.0
				_add_grass_platform(cursor_x, current_y, plat_w, 260.0, grass_col)
				if level_num >= 2:
					_add_slime(cursor_x + 170.0, current_y, cursor_x + 32.0, cursor_x + plat_w - 32.0, slime_speed, seg % 3)
				if seg == 0:
					_add_collectible(cursor_x + plat_w * 0.5, current_y - 110.0, true)
				cursor_x += plat_w
			1:
				var gap := 130.0
				_add_water_hazard(cursor_x + gap * 0.5, current_y + 130.0, gap)
				cursor_x += gap
				current_y = clampf(current_y - 70.0, 390.0, 590.0)
				var plat_w := 360.0
				_add_grass_platform(cursor_x, current_y, plat_w, 300.0, grass_col)
				_add_slime(cursor_x + 180.0, current_y, cursor_x + 34.0, cursor_x + plat_w - 34.0, slime_speed * 1.05, (seg + 1) % 3)
				if level_num >= 3:
					_add_thorn(cursor_x + 100.0, current_y - 12.0)
				if seg == segments / 2:
					_add_collectible(cursor_x + 180.0, current_y - 120.0, true)
				cursor_x += plat_w
			2:
				var ravine := 310.0
				_add_water_hazard(cursor_x + ravine * 0.5, 690.0, ravine)
				_add_moving_or_bridge(cursor_x + 70.0, current_y - 10.0, Vector2(ravine - 150.0, 0.0), 1.35 + level_num * 0.08, Vector2(130.0, 24.0), false)
				_add_coin_arc(cursor_x + 80.0, current_y - 95.0, 3)
				cursor_x += ravine
				var plat_w := 320.0
				_add_grass_platform(cursor_x, current_y, plat_w, 280.0, grass_col)
				_add_slime(cursor_x + 160.0, current_y, cursor_x + 32.0, cursor_x + plat_w - 32.0, slime_speed, (seg + 2) % 3)
				cursor_x += plat_w
			_:
				var gap := 120.0
				_add_water_hazard(cursor_x + gap * 0.5, 690.0, gap)
				cursor_x += gap
				_add_moving_or_bridge(cursor_x + 65.0, current_y - 45.0, Vector2(0.0, -70.0), 1.45, Vector2(125.0, 24.0), false)
				cursor_x += 225.0
				current_y = clampf(current_y - 80.0, 370.0, 560.0)
				var plat_w := 370.0
				_add_grass_platform(cursor_x, current_y, plat_w, 320.0, grass_col)
				_add_thorn(cursor_x + 120.0, current_y - 12.0)
				_add_slime(cursor_x + 250.0, current_y, cursor_x + 175.0, cursor_x + plat_w - 32.0, slime_speed * 1.1, seg % 3)
				if seg == segments - 2:
					_add_collectible(cursor_x + 150.0, current_y - 105.0, true)
				cursor_x += plat_w

		if seg == 1 or seg == segments - 2:
			_add_checkpoint(cursor_x - 240.0, current_y)

	# Final Sanctuary Platform + Exit Gate
	cursor_x += 115.0
	var final_y := clampf(current_y, 440.0, 580.0)
	_add_grass_platform(cursor_x, final_y, 340.0, 280.0, grass_col)
	_add_coin_arc(cursor_x + 55.0, final_y - 60.0, 3)

	var exit_gate := EXIT_SCENE.instantiate()
	exit_gate.position = Vector2(cursor_x + 240.0, final_y)
	exit_gate.level_completed.connect(_on_level_completed)
	world_container.add_child(exit_gate)

	# Player + Smooth Camera
	player = PLAYER_SCENE.instantiate()
	player.position = Vector2(90.0, 500.0)
	player.health_changed.connect(hud.update_hearts)
	player.died.connect(_on_player_died)
	world_container.add_child(player)

	camera = Camera2D.new()
	camera.position_smoothing_enabled = true
	camera.position_smoothing_speed = 7.0
	camera.limit_left = 0
	camera.limit_top = 0
	camera.limit_right = int(cursor_x + 420.0)
	camera.limit_bottom = 840
	player.add_child(camera)
	camera.make_current()

	hud.setup_level(level_num, meta["name"], player)
	hud.update_stats(coins, stars, score)

func _add_grass_platform(x: float, y: float, w: float, h: float, grass_col: Color) -> void:
	var body := StaticBody2D.new()
	body.position = Vector2(x + w * 0.5, y + h * 0.5)

	var shape := CollisionShape2D.new()
	var rect := RectangleShape2D.new()
	rect.size = Vector2(w, h)
	shape.shape = rect
	body.add_child(shape)

	var earth := ColorRect.new()
	earth.color = Color(0.54, 0.33, 0.20)
	earth.position = Vector2(-w * 0.5, -h * 0.5 + 10.0)
	earth.size = Vector2(w, h - 10.0)
	body.add_child(earth)

	var grass := ColorRect.new()
	grass.color = grass_col
	grass.position = Vector2(-w * 0.5, -h * 0.5)
	grass.size = Vector2(w, 20.0)
	body.add_child(grass)

	world_container.add_child(body)

func _add_moving_or_bridge(x: float, y: float, offset: Vector2, spd: float, psize: Vector2, is_bridge: bool) -> void:
	var plat := MOVING_PLAT_SCENE.instantiate()
	plat.position = Vector2(x, y)
	plat.move_offset = offset
	plat.speed = spd
	plat.platform_size = psize
	plat.is_bridge = is_bridge
	var cs: CollisionShape2D = plat.get_node("CollisionShape2D")
	var rect := RectangleShape2D.new()
	rect.size = psize
	cs.shape = rect
	world_container.add_child(plat)

func _add_collectible(x: float, y: float, is_star: bool) -> void:
	var col := COLLECTIBLE_SCENE.instantiate()
	col.position = Vector2(x, y)
	col.is_star = is_star
	col.collected.connect(_on_item_collected)
	world_container.add_child(col)

func _add_coin_arc(start_x: float, peak_y: float, count: int) -> void:
	for i in range(count):
		_add_collectible(start_x + i * 50.0, peak_y, false)

func _add_checkpoint(x: float, y: float) -> void:
	var cp := CHECKPOINT_SCENE.instantiate()
	cp.position = Vector2(x, y)
	world_container.add_child(cp)

func _add_slime(x: float, y: float, min_x: float, max_x: float, spd: float, variant: int) -> void:
	var slime := SLIME_SCENE.instantiate()
	slime.position = Vector2(x, y)
	slime.min_x = min_x
	slime.max_x = max_x
	slime.speed = spd
	slime.variant = variant
	slime.stomped.connect(_on_slime_stomped)
	world_container.add_child(slime)

func _add_thorn(x: float, y: float) -> void:
	var haz := Area2D.new()
	haz.set_script(HAZARD_SCRIPT)
	haz.position = Vector2(x, y)
	var cs := CollisionShape2D.new()
	var rect := RectangleShape2D.new()
	rect.size = Vector2(40, 24)
	cs.shape = rect
	haz.add_child(cs)
	world_container.add_child(haz)

func _add_water_hazard(x: float, y: float, width: float) -> void:
	var haz := Area2D.new()
	haz.set_script(HAZARD_SCRIPT)
	haz.position = Vector2(x, y)
	haz.is_pit_water = true
	haz.box_size = Vector2(width, 180)
	var cs := CollisionShape2D.new()
	var rect := RectangleShape2D.new()
	rect.size = Vector2(width, 180)
	cs.shape = rect
	haz.add_child(cs)
	world_container.add_child(haz)

func _on_item_collected(is_star: bool) -> void:
	if is_star:
		stars += 1
		score += 100
	else:
		coins += 1
		score += 10
	hud.update_stats(coins, stars, score)

func _on_slime_stomped(pts: int) -> void:
	score += pts
	hud.update_stats(coins, stars, score)

func _on_level_completed() -> void:
	var final_score: int = score + player.hearts * 50 + 200
	var rating := clampi(stars, 1, 3)
	GameManager.record_level_complete(GameManager.current_level, rating, final_score, coins)
	get_tree().paused = true
	hud.show_level_complete(rating, final_score, coins)

func _on_player_died() -> void:
	get_tree().paused = true
	hud.show_game_over()
