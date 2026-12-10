<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<style>
* { box-sizing: border-box; }
body { margin: 0; background: #f4f6f8; color: #263344; font: 15px/1.5 Arial, sans-serif; }
a { color: #2459a6; }
button, input, select, textarea { font: inherit; }
a, button, input, select, textarea { outline-offset: 3px; }
:focus-visible { outline: 2px solid #2459a6; }
h1, h2 { margin: 0 0 24px; font-size: 24px; line-height: 1.3; font-weight: 600; }
h4 { font-size: 18px; margin-bottom: 16px; }
.site-header { background: #fff; border-bottom: 1px solid #dce2e9; }
.header-inner { max-width: 1200px; margin: auto; padding: 18px 24px; }
.brand { display: inline-block; color: #263344; font-size: 18px; font-weight: 700; text-decoration: none; margin-bottom: 12px; }
.site-nav { display: flex; flex-wrap: wrap; gap: 6px; align-items: center; }
.site-nav > a { padding: 7px 10px; border-radius: 4px; color: #465568; text-decoration: none; }
.site-nav > a:hover { background: #edf2f8; color: #2459a6; }
.site-nav form { margin-left: auto; }
.page { width: calc(100% - 40px); max-width: 1152px; margin: 28px auto; padding: 28px; background: white; border: 1px solid #dce2e9; border-radius: 6px; }
.page-form { max-width: 680px; }
.page > .container { width: auto; margin: 0; padding: 0; }
.form-label, form > label { display: block; margin: 0 0 6px; font-weight: 600; }
.form-control, .form-select { display: block; width: 100%; padding: 9px 11px; margin-bottom: 18px; border: 1px solid #bac5d1; border-radius: 4px; color: #263344; background: #fff; }
input[type="checkbox"] { width: auto; accent-color: #2459a6; }
input[type="date"] { max-width: 260px; }
textarea { min-height: 100px; resize: vertical; }
.btn { display: inline-block; padding: 8px 13px; margin: 0 4px 4px 0; border: 1px solid #bac5d1; border-radius: 4px; background: #fff; color: #34465b; line-height: 1.5; text-align: center; text-decoration: none; cursor: pointer; }
.btn:hover { background: #edf2f8; }
.btn-primary, .btn-success { background: #2459a6; border-color: #2459a6; color: white; }
.btn-primary:hover, .btn-success:hover { background: #194684; color: white; }
.btn-danger { color: #a4262c; border-color: #ddb4b7; }
.btn-danger:hover { background: #fff0f0; }
.btn-sm { font-size: 13px; padding: 5px 9px; }
.table-scroll { width: 100%; overflow-x: auto; margin: 16px 0 22px; }
.table { width: 100%; border-collapse: collapse; text-align: left; font-size: 14px; }
.table th, .table td { padding: 12px; border-bottom: 1px solid #dce2e9; vertical-align: middle; }
.table th { background: #f1f4f8; color: #465568; font-weight: 600; }
.table-striped tr:nth-child(even) td { background: #fafbfc; }
.table td { overflow-wrap: anywhere; }
.table td:last-child { min-width: 150px; }
.table td .form-control { min-width: 80px; margin: 0; }
.table form, .pedido-acciones form { display: inline; }
.alert { padding: 12px 15px; margin-bottom: 20px; border: 1px solid; border-radius: 4px; }
.alert-danger { color: #8d252b; background: #fff2f2; border-color: #e8c5c7; }
.alert-success { color: #24583c; background: #eef7f1; border-color: #c5dece; }
.mb-3 { margin-bottom: 16px; }
.mt-4 { margin-top: 24px; }
.login-page { min-height: 100vh; display: flex; align-items: center; justify-content: center; padding: 24px; }
.login-card { width: 100%; max-width: 390px; padding: 32px; border: 1px solid #dce2e9; border-radius: 6px; background: white; }
.login-card .brand { margin-bottom: 24px; }
.login-card h1 { font-size: 22px; }
.login-card .btn { width: 100%; margin: 4px 0 0; }
@media (max-width: 600px) {
    .header-inner { padding: 16px; }
    .site-nav { gap: 2px; }
    .site-nav > a { padding: 7px; }
    .site-nav form { margin-left: 0; }
    .page { width: calc(100% - 24px); margin: 16px auto; padding: 18px; }
    .table th, .table td { padding: 9px; }
    .login-card { padding: 24px; }
}
</style>
