extends AnimatableBody2D

@export var move_offset: Vector2 = Vector2(140, 0)
@export var speed: float = 1.5
@export var platform_size: Vector2 = Vector2(140, 26)
@export var is_bridge: bool = false

var _origin: Vector2
var _phase: float = 0.0

func _ready() -> void:
	_origin = global_position

func _physics_process(delta: float) -> void:
	if move_offset != Vector2.ZERO:
		_phase += delta * speed
		var t := (sin(_phase) + 1.0) * 0.5
		global_position = _origin + move_offset * t
	queue_redraw()

func _draw() -> void:
	if is_bridge:
		draw_rect(Rect2(-platform_size.x * 0.5, -platform_size.y * 0.5, platform_size.x, platform_size.y), Color(0.66, 0.43, 0.23))
	else:
		draw_rect(Rect2(-platform_size.x * 0.5, -platform_size.y * 0.5, platform_size.x, platform_size.y), Color(0.18, 0.42, 0.45))
		draw_rect(Rect2(-platform_size.x * 0.5 + 4, -platform_size.y * 0.5 + 3, platform_size.x - 8, 6), Color(0.39, 1.0, 0.85))
