// MyLoggiz Pocket — window.Pocket (components/bundle.js). Builders return HTML strings
// styled by components/bundle.css; they are documentation for the Compose components.

export type State = '' | 'is-hovered' | 'is-pressed' | 'is-focused';
export interface Common { state?: State; disabled?: boolean; act?: string; id?: string }
export interface Note { id: string; title: string; body: string; pinned: boolean; edited: number }

export interface FabProps extends Common {}
export interface ButtonProps extends Common { kind?: 'filled' | 'danger' | 'text'; icon?: IconName }
export interface IconButtonProps extends Common { tonal?: boolean; cls?: 'sm' | '' }
export interface EditPreviewToggleProps { pressed?: 'edit' | 'preview'; focused?: 'edit' | 'preview' }
export interface SearchFieldProps { state?: '' | 'is-focused'; static?: boolean; caret?: boolean }
export interface NoteCardProps { state?: State }
export interface PinnedTileProps { state?: State }
export interface SearchResultProps { state?: State }
export interface ChecklistItemProps { state?: State; line?: number }
export interface NoteMetaProps { saved?: boolean }
export interface MenuProps { pressed?: 0 | 1 | 2 }
export interface DialogProps { cancelState?: State; deleteState?: State }
export interface SnackbarProps { error?: boolean }
export type EmptyStateKind = 'notes' | 'start' | 'none';
export type IconName = 'search' | 'import' | 'pencil' | 'eye' | 'pin' | 'unpin' | 'more' | 'back_ios' | 'back_android' | 'close' | 'export' | 'trash' | 'check' | 'check_circle' | 'alert' | 'note' | 'search_off' | 'h' | 'b' | 'i' | 'ul' | 'task' | 'quote' | 'code' | 'link';

export interface PocketUi {
  fab(o?: FabProps): string;
  btn(label: string, o?: ButtonProps): string;
  iconBtn(icon: IconName, label: string, o?: IconButtonProps): string;
  tbtn(k: IconName, label: string, o?: Common): string;
  toolbar(): string;
  toggle(mode: 'edit' | 'preview', o?: EditPreviewToggleProps): string;
  field(query: string, o?: SearchFieldProps): string;
  label(text: string): string;
  card(n: Note, o?: NoteCardProps): string;
  tile(n: Note, index: number, o?: PinnedTileProps): string;
  result(n: Note, query: string, o?: SearchResultProps): string;
  task(html: string, checked: boolean, o?: ChecklistItemProps): string;
  meta(n: Note, o?: NoteMetaProps): string;
  menu(pinned: boolean, o?: MenuProps): string;
  dialog(title: string, o?: DialogProps): string;
  snack(text: string, o?: SnackbarProps): string;
  empty(kind: EmptyStateKind, query?: string): string;
}

/** Clickable phone prototype: new Pocket.Phone(host, { notes: 'inuse' | 'first' | 'none' | …, screen: 'list' | 'note' | 'search', … }) */
export declare class Phone { constructor(host: HTMLElement, o?: Record<string, unknown>); render(): void }

export interface Pocket {
  ui: PocketUi; ic(name: IconName, sizeClass?: 's16' | 's20' | 's40'): string;
  md(markdown: string): string; hl(markdown: string): string;
  Phone: typeof Phone; setPlatform(p: 'ios' | 'android'): void;
}
