extends Area2D

signal stomped(points: int)

@export var min_x: float = 0.0
@export var max_x: float = 200.0
@export var speed: float = 75.0
@export var variant: int = 0

var _dir: float = 1.0
var _alive: bool = true
var _squish_timer: float = 0.0
var _phase: float = 0.0

func _ready() -> void:
	body_entered.connect(_on_body_entered)

func _physics_process(delta: float) -> void:
	_phase += delta * 5.2
	if not _alive:
		_squish_timer -= delta
		if _squish_timer <= 0.0:
			queue_free()
		queue_redraw()
		return

	global_position.x += _dir * speed * delta
	if global_position.x <= min_x:
		global_position.x = min_x
		_dir = 1.0
	elif global_position.x >= max_x:
		global_position.x = max_x
		_dir = -1.0
	queue_redraw()

func _on_body_entered(body: Node2D) -> void:
	if not _alive or not body.is_in_group("player"):
		return
	if body.velocity.y > 40.0 and body.global_position.y < global_position.y - 6.0:
		_alive = false
		_squish_timer = 0.45
		body.bounce(-600.0)
		AudioManager.play_stomp()
		stomped.emit(50)
	else:
		body.apply_damage(global_position)

func _draw() -> void:
	var colors := [Color(0.26, 0.91, 0.48), Color(1.0, 0.37, 0.56), Color(0.22, 0.74, 0.97)]
	var body_col: Color = colors[variant % colors.size()]
	var sx := 1.38 if not _alive else 1.0 + 0.10 * sin(_phase)
	var sy := 0.35 if not _alive else 1.0 - 0.10 * sin(_phase)
	var hop := absf(sin(_phase * 0.5)) * 5.0 if _alive else 0.0

	draw_set_transform(Vector2(0, -hop), 0.0, Vector2(sx, sy))
	draw_rect(Rect2(-22, -32, 44, 32), body_col)
	draw_circle(Vector2(-8, -22), 4.0, Color(1, 1, 1, 0.55))
	if _alive:
		var look := _dir * 3.0
		draw_circle(Vector2(-7 + look, -15), 5.0, Color.WHITE)
		draw_circle(Vector2(8 + look, -15), 5.0, Color.WHITE)
		draw_circle(Vector2(-6.5 + look * 1.4, -15), 2.5, Color(0.1, 0.14, 0.18))
		draw_circle(Vector2(8.5 + look * 1.4, -15), 2.5, Color(0.1, 0.14, 0.18))
	draw_set_transform(Vector2.ZERO, 0.0, Vector2.ONE)
