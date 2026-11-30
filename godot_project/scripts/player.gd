extends CharacterBody2D

signal health_changed(hearts: int, max_hearts: int)
signal died

const MOVE_SPEED := 360.0
const ACCEL := 2200.0
const FRICTION := 2000.0
const GRAVITY := 1900.0
const JUMP_VELOCITY := -780.0
const COYOTE_MAX := 0.11
const JUMP_BUFFER_MAX := 0.13

enum AnimState { IDLE, RUN, JUMP, FALL, LAND, HURT }

var max_hearts: int = 3
var hearts: int = 3
var respawn_position: Vector2 = Vector2(90, 500)

var touch_left: bool = false
var touch_right: bool = false
var touch_jump_held: bool = false

var shield_active: bool = false
var boots_timer: float = 0.0
var magnet_timer: float = 0.0

var _coyote_timer: float = 0.0
var _jump_buffer: float = 0.0
var _invuln_timer: float = 0.0
var _land_timer: float = 0.0
var _anim_time: float = 0.0
var _was_on_floor: bool = false
var _facing_right: bool = true
var _anim_state: AnimState = AnimState.IDLE
var _visual_scale: Vector2 = Vector2.ONE

func _ready() -> void:
	add_to_group("player")
	respawn_position = global_position
	health_changed.emit(hearts, max_hearts)

func activate_powerup(ptype: String) -> bool:
	match ptype:
		"shield":
			if shield_active: return false
			if not GameManager.consume_powerup("shield"): return false
			shield_active = true
		"boots":
			if boots_timer > 0.5: return false
			if not GameManager.consume_powerup("boots"): return false
			boots_timer = 15.0
		"magnet":
			if magnet_timer > 0.5: return false
			if not GameManager.consume_powerup("magnet"): return false
			magnet_timer = 20.0
		_:
			return false
	AudioManager.play_star()
	return true

func request_jump() -> void:
	_jump_buffer = JUMP_BUFFER_MAX
	touch_jump_held = true

func release_jump() -> void:
	touch_jump_held = false

func set_checkpoint(pos: Vector2) -> void:
	respawn_position = pos

func bounce(power: float = -1100.0) -> void:
	velocity.y = power
	_visual_scale = Vector2(0.76, 1.30)
	AudioManager.play_jump()

func apply_damage(from_pos: Vector2, force_respawn: bool = false) -> void:
	if _invuln_timer > 0.0 and not force_respawn:
		return
	if not force_respawn and shield_active:
		shield_active = false
		_invuln_timer = 1.4
		AudioManager.play_checkpoint()
		return

	hearts = maxi(0, hearts - 1)
	health_changed.emit(hearts, max_hearts)
	AudioManager.play_hurt()

	if hearts <= 0:
		died.emit()
		return

	_invuln_timer = 1.6
	if force_respawn:
		global_position = respawn_position
		velocity = Vector2.ZERO
	else:
		var dir := -1.0 if global_position.x < from_pos.x else 1.0
		velocity = Vector2(dir * 280.0, -430.0)

func _physics_process(delta: float) -> void:
	_anim_time += delta
	_invuln_timer = maxf(0.0, _invuln_timer - delta)
	_land_timer = maxf(0.0, _land_timer - delta)
	boots_timer = maxf(0.0, boots_timer - delta)
	magnet_timer = maxf(0.0, magnet_timer - delta)

	if Input.is_action_just_pressed("jump"):
		_jump_buffer = JUMP_BUFFER_MAX
	else:
		_jump_buffer = maxf(0.0, _jump_buffer - delta)

	if is_on_floor():
		_coyote_timer = COYOTE_MAX
		if not _was_on_floor and velocity.y >= 0.0:
			_land_timer = 0.14
			_visual_scale = Vector2(1.22, 0.78)
			AudioManager.play_land()
	else:
		_coyote_timer = maxf(0.0, _coyote_timer - delta)

	var dir := Input.get_axis("move_left", "move_right")
	if touch_left:
		dir -= 1.0
	if touch_right:
		dir += 1.0
	dir = clampf(dir, -1.0, 1.0)

	var max_spd := 460.0 if boots_timer > 0.0 else MOVE_SPEED
	if absf(dir) > 0.05:
		velocity.x = move_toward(velocity.x, dir * max_spd, ACCEL * delta)
		_facing_right = dir > 0.0
	else:
		velocity.x = move_toward(velocity.x, 0.0, FRICTION * delta)

	if _jump_buffer > 0.0 and _coyote_timer > 0.0:
		velocity.y = -885.0 if boots_timer > 0.0 else JUMP_VELOCITY
		_jump_buffer = 0.0
		_coyote_timer = 0.0
		_visual_scale = Vector2(0.80, 1.24)
		AudioManager.play_jump()

	var jump_held := Input.is_action_pressed("jump") or touch_jump_held
	if not jump_held and velocity.y < -250.0:
		velocity.y += GRAVITY * 1.45 * delta
	else:
		velocity.y = minf(velocity.y + GRAVITY * delta, 1050.0)

	_was_on_floor = is_on_floor()
	move_and_slide()

	_visual_scale = _visual_scale.lerp(Vector2.ONE, minf(delta * 10.0, 1.0))

	if _invuln_timer > 1.25:
		_anim_state = AnimState.HURT
	elif not is_on_floor() and velocity.y < -40.0:
		_anim_state = AnimState.JUMP
	elif not is_on_floor():
		_anim_state = AnimState.FALL
	elif _land_timer > 0.0:
		_anim_state = AnimState.LAND
	elif absf(velocity.x) > 25.0:
		_anim_state = AnimState.RUN
	else:
		_anim_state = AnimState.IDLE

	queue_redraw()

func _draw() -> void:
	if magnet_timer > 0.0:
		draw_arc(Vector2.ZERO, 44.0 + 6.0 * sin(_anim_time * 8.0), 0.0, TAU, 32, Color(0.25, 0.77, 1.0, 0.45), 3.0)
	if shield_active:
		draw_arc(Vector2.ZERO, 40.0 + 3.0 * sin(_anim_time * 5.0), 0.0, TAU, 32, Color(0.0, 0.9, 0.46, 0.85), 3.5)

	if _invuln_timer > 0.0 and int(_invuln_timer * 16.0) % 2 == 0:
		return

	var face := 1.0 if _facing_right else -1.0
	var bob := sin(_anim_time * 4.0) * 2.0 if _anim_state == AnimState.IDLE else 0.0
	var stride := sin(_anim_time * 15.0) * 7.0 if _anim_state == AnimState.RUN else 0.0

	draw_set_transform(Vector2(0, 31), 0.0, Vector2(_visual_scale.x * face, _visual_scale.y))
	draw_rect(Rect2(-20, -42 + bob, 12, 22), Color(0.55, 0.31, 0.16))
	var wave := sin(_anim_time * 16.0) * 5.0 if _anim_state != AnimState.IDLE else sin(_anim_time * 3.0) * 1.5
	draw_colored_polygon(PackedVector2Array([
		Vector2(-3, -38 + bob), Vector2(-21, -35 + wave + bob),
		Vector2(-18, -27 + wave + bob), Vector2(-2, -32 + bob)
	]), Color(1.0, 0.44, 0.26))
	draw_rect(Rect2(-9 + stride, -16, 8, 16), Color(0.24, 0.30, 0.35))
	draw_rect(Rect2(2 - stride, -16, 8, 16), Color(0.17, 0.21, 0.25))
	draw_rect(Rect2(-13, -39 + bob, 26, 25), Color(0.18, 0.62, 0.36))
	draw_rect(Rect2(-13, -22 + bob, 26, 4), Color(1.0, 0.79, 0.16))
	draw_circle(Vector2(0, -49 + bob), 14.0, Color(1.0, 0.84, 0.65))
	draw_circle(Vector2(6.5, -50 + bob), 4.0, Color.WHITE)
	draw_circle(Vector2(7.5, -50 + bob), 2.2, Color(0.12, 0.16, 0.20))
	draw_rect(Rect2(-18, -61 + bob, 36, 7), Color(0.11, 0.43, 0.24))
	draw_rect(Rect2(-12, -72 + bob, 24, 13), Color(0.16, 0.56, 0.33))
	draw_line(Vector2(-8, -63 + bob), Vector2(-18, -74 + bob), Color(1.0, 0.44, 0.26), 4.0)
	draw_set_transform(Vector2.ZERO, 0.0, Vector2.ONE)
