### Dairy Sathi Application: Master Component Inventory

1. PWA Infrastructure & Service Worker > React 18.2 Runtime Engine Component 2. PWA Infrastructure & Service Worker > Vite 5.0 Application Build Engine 3. PWA Infrastructure & Service Worker > Tailwind CSS 3.4 Design Token Compiler 4. PWA Infrastructure & Service Worker > React Router 6.20 Routing Engine 5. PWA Infrastructure & Service Worker > AuthContext React Context API State Provider 6. PWA Infrastructure & Service Worker > FarmDataContext React Context API State

Provider 7. PWA Infrastructure & Service Worker > SyncContext React Context API State Provider 8. PWA Infrastructure & Service Worker > React Hook Form 7.48 Validation Handler 9. PWA Infrastructure & Service Worker > Lucide React 0.263 Vector Icon Set Component

10. PWA Infrastructure & Service Worker > Recharts 2.10 Render Engine Component 11. PWA Infrastructure & Service Worker > react-i18next 13.5 Localization Provider 12. PWA Infrastructure & Service Worker > Workbox 7.0 Service Worker Core Instance 13. PWA Infrastructure & Service Worker > date-fns 3.0 Date Processing Utility Library 14. PWA Infrastructure & Service Worker > Dexie.js 3.2 IndexedDB Client Instance 15. PWA Infrastructure & Service Worker > LocalStorage Application Configuration Key

Store 16. PWA Infrastructure & Service Worker > Service Worker Background Sync Queue

Handler (syncQueue) 17. PWA Infrastructure & Service Worker > Workbox Background Sync Event Trigger

(sync-queue-retry) 18. PWA Infrastructure & Service Worker > Workbox Service Worker Offline Fallback

Handler (offline-cache-fallback) 19. PWA Infrastructure & Service Worker > Vite PWA Web App Manifest Compiler 20. PWA Infrastructure & Service Worker > Service Worker Cache Strategy Manager

(StaleWhileRevalidate) 21. PWA Infrastructure & Service Worker > Service Worker Cache Strategy Manager

(CacheFirst) 22. PWA Infrastructure & Service Worker > Service Worker Cache Strategy Manager

(NetworkFirst) 23. PWA Infrastructure & Service Worker > LocalStorage Key - User Auth Token Cache

(ds\_auth\_token) 24. PWA Infrastructure & Service Worker > LocalStorage Key - User Language Preference

(ds\_user\_lang) 25. PWA Infrastructure & Service Worker > LocalStorage Key - Active Farm Identifier

(ds\_active\_farmer\_id) 26. PWA Infrastructure & Service Worker > LocalStorage Key - Navigation Drawer State

(ds\_nav\_drawer\_state) 27. PWA Infrastructure & Service Worker > LocalStorage Key - Theme Preference

(ds\_theme\_mode) 28. Database Schema Tables, Collections & Indexes > Table farmers > farmer\_id Primary

Key Attribute

29. Database Schema Tables, Collections & Indexes > Table farmers > owner\_name Attribute

30. Database Schema Tables, Collections & Indexes > Table farmers > farm\_name Attribute 31. Database Schema Tables, Collections & Indexes > Table farmers > phone\_number

Attribute 32. Database Schema Tables, Collections & Indexes > Table farmers > state Attribute 33. Database Schema Tables, Collections & Indexes > Table farmers > district Attribute 34. Database Schema Tables, Collections & Indexes > Table farmers > village\_town

Attribute 35. Database Schema Tables, Collections & Indexes > Table farmers > cooperative\_name

Attribute 36. Database Schema Tables, Collections & Indexes > Table farmers >

cooperative\_member\_id Attribute 37. Database Schema Tables, Collections & Indexes > Table farmers > regular\_vet\_name

Attribute 38. Database Schema Tables, Collections & Indexes > Table farmers > regular\_vet\_contact

Attribute 39. Database Schema Tables, Collections & Indexes > Table farmers > ai\_technician\_name

Attribute 40. Database Schema Tables, Collections & Indexes > Table farmers >

ai\_technician\_contact Attribute 41. Database Schema Tables, Collections & Indexes > Table farmers > firebase\_synced

System Flag Attribute 42. Database Schema Tables, Collections & Indexes > Table farmers > created\_at ISO

Timestamp Attribute 43. Database Schema Tables, Collections & Indexes > Table farmers > updated\_at ISO

Timestamp Attribute 44. Database Schema Tables, Collections & Indexes > Table animals > animal\_id Primary

Key Attribute 45. Database Schema Tables, Collections & Indexes > Table animals > farmer\_id Foreign

Key Attribute 46. Database Schema Tables, Collections & Indexes > Table animals > name Attribute 47. Database Schema Tables, Collections & Indexes > Table animals > tag\_number Attribute

(Unique Constraint) 48. Database Schema Tables, Collections & Indexes > Table animals > species Attribute

(Cow / Buffalo) 49. Database Schema Tables, Collections & Indexes > Table animals > gender Attribute

(Male / Female) 50. Database Schema Tables, Collections & Indexes > Table animals > date\_of\_birth

Attribute 51. Database Schema Tables, Collections & Indexes > Table animals > age\_group\_selected

Attribute 52. Database Schema Tables, Collections & Indexes > Table animals > breed Attribute

53. Database Schema Tables, Collections & Indexes > Table animals > mother\_id Foreign Key Attribute

54. Database Schema Tables, Collections & Indexes > Table animals > father\_id Foreign Key Attribute

55. Database Schema Tables, Collections & Indexes > Table animals > how\_obtained Attribute

56. Database Schema Tables, Collections & Indexes > Table animals > purchase\_price Attribute

57. Database Schema Tables, Collections & Indexes > Table animals > purchase\_date Attribute

58. Database Schema Tables, Collections & Indexes > Table animals > purchased\_from Attribute

59. Database Schema Tables, Collections & Indexes > Table animals > lactation\_number Attribute

60. Database Schema Tables, Collections & Indexes > Table animals > last\_calving\_date Attribute

61. Database Schema Tables, Collections & Indexes > Table animals > weight\_kg Attribute 62. Database Schema Tables, Collections & Indexes > Table animals > weighing\_date

Attribute 63. Database Schema Tables, Collections & Indexes > Table animals > status Attribute

(Active / Sold / Deceased) 64. Database Schema Tables, Collections & Indexes > Table animals > status\_change\_date

Attribute 65. Database Schema Tables, Collections & Indexes > Table animals >

status\_change\_reason Attribute 66. Database Schema Tables, Collections & Indexes > Table animals > notes Attribute 67. Database Schema Tables, Collections & Indexes > Table animals > photo\_url Attribute 68. Database Schema Tables, Collections & Indexes > Table animals > firebase\_synced

System Flag Attribute 69. Database Schema Tables, Collections & Indexes > Table animals > created\_at ISO

Timestamp Attribute 70. Database Schema Tables, Collections & Indexes > Table animals > updated\_at ISO

Timestamp Attribute 71. Database Schema Tables, Collections & Indexes > Table production\_status > status\_id

Primary Key Attribute 72. Database Schema Tables, Collections & Indexes > Table production\_status > animal\_id

Foreign Key Attribute 73. Database Schema Tables, Collections & Indexes > Table production\_status > farmer\_id

Foreign Key Attribute 74. Database Schema Tables, Collections & Indexes > Table production\_status > stage

Attribute (Milking / Pregnant / Dry / Open / Barren) 75. Database Schema Tables, Collections & Indexes > Table production\_status > start\_date

Attribute

76. Database Schema Tables, Collections & Indexes > Table production\_status > is\_active Attribute

77. Database Schema Tables, Collections & Indexes > Table production\_status > firebase\_synced System Flag Attribute

78. Database Schema Tables, Collections & Indexes > Table production\_status > created\_at ISO Timestamp Attribute

79. Database Schema Tables, Collections & Indexes > Table production\_status > updated\_at ISO Timestamp Attribute

80. Database Schema Tables, Collections & Indexes > Table heat\_records > heat\_id Primary Key Attribute

81. Database Schema Tables, Collections & Indexes > Table heat\_records > animal\_id Foreign Key Attribute

82. Database Schema Tables, Collections & Indexes > Table heat\_records > farmer\_id Foreign Key Attribute

83. Database Schema Tables, Collections & Indexes > Table heat\_records > heat\_date Attribute

84. Database Schema Tables, Collections & Indexes > Table heat\_records > heat\_intensity Attribute (Weak / Moderate / Strong)

85. Database Schema Tables, Collections & Indexes > Table heat\_records > symptoms\_json Attribute

86. Database Schema Tables, Collections & Indexes > Table heat\_records > notes Attribute 87. Database Schema Tables, Collections & Indexes > Table heat\_records >

firebase\_synced System Flag Attribute 88. Database Schema Tables, Collections & Indexes > Table heat\_records > created\_at ISO

Timestamp Attribute 89. Database Schema Tables, Collections & Indexes > Table heat\_records > updated\_at

ISO Timestamp Attribute 90. Database Schema Tables, Collections & Indexes > Table inseminations > ai\_id Primary

Key Attribute 91. Database Schema Tables, Collections & Indexes > Table inseminations > animal\_id

Foreign Key Attribute 92. Database Schema Tables, Collections & Indexes > Table inseminations > farmer\_id

Foreign Key Attribute 93. Database Schema Tables, Collections & Indexes > Table inseminations > ai\_date

Attribute 94. Database Schema Tables, Collections & Indexes > Table inseminations >

semen\_company Attribute 95. Database Schema Tables, Collections & Indexes > Table inseminations > bull\_name

Attribute 96. Database Schema Tables, Collections & Indexes > Table inseminations >

bull\_tag\_number Attribute 97. Database Schema Tables, Collections & Indexes > Table inseminations > bull\_breed

Attribute

98. Database Schema Tables, Collections & Indexes > Table inseminations > technician\_name Attribute

99. Database Schema Tables, Collections & Indexes > Table inseminations > ai\_cost Attribute

100. Database Schema Tables, Collections & Indexes > Table inseminations > lactation\_number Attribute

101. Database Schema Tables, Collections & Indexes > Table inseminations > pd\_test\_result Attribute (Positive / Negative / Pending / Not Done)

102. Database Schema Tables, Collections & Indexes > Table inseminations > pd\_test\_date Attribute

103. Database Schema Tables, Collections & Indexes > Table inseminations > pd\_test\_method Attribute

104. Database Schema Tables, Collections & Indexes > Table inseminations > pd\_tested\_by Attribute

105. Database Schema Tables, Collections & Indexes > Table inseminations > pd\_test\_cost Attribute

106. Database Schema Tables, Collections & Indexes > Table inseminations > expected\_calving\_date Attribute

107. Database Schema Tables, Collections & Indexes > Table inseminations > is\_failed\_by\_heat\_return Attribute

108. Database Schema Tables, Collections & Indexes > Table inseminations > firebase\_synced System Flag Attribute

109. Database Schema Tables, Collections & Indexes > Table inseminations > created\_at ISO Timestamp Attribute

110. Database Schema Tables, Collections & Indexes > Table inseminations > updated\_at ISO Timestamp Attribute

111. Database Schema Tables, Collections & Indexes > Table calving\_records > calving\_id Primary Key Attribute

112. Database Schema Tables, Collections & Indexes > Table calving\_records > mother\_id Foreign Key Attribute

113. Database Schema Tables, Collections & Indexes > Table calving\_records > farmer\_id Foreign Key Attribute

114. Database Schema Tables, Collections & Indexes > Table calving\_records > calving\_date Attribute

115. Database Schema Tables, Collections & Indexes > Table calving\_records > calving\_time Attribute

116. Database Schema Tables, Collections & Indexes > Table calving\_records > number\_of\_calves Attribute (Single / Twin)

117. Database Schema Tables, Collections & Indexes > Table calving\_records > calving\_ease Attribute

118. Database Schema Tables, Collections & Indexes > Table calving\_records > lactation\_number Attribute

119. Database Schema Tables, Collections & Indexes > Table calving\_records > vet\_cost Attribute

120. Database Schema Tables, Collections & Indexes > Table calving\_records > mother\_condition Attribute

121. Database Schema Tables, Collections & Indexes > Table calving\_records > placenta\_expelled Attribute

122. Database Schema Tables, Collections & Indexes > Table calving\_records > placenta\_expelled\_time Attribute

123. Database Schema Tables, Collections & Indexes > Table calving\_records > colostrum\_fed Attribute

124. Database Schema Tables, Collections & Indexes > Table calving\_records > colostrum\_fed\_time Attribute

125. Database Schema Tables, Collections & Indexes > Table calving\_records > colostrum\_fed\_amount\_liters Attribute

126. Database Schema Tables, Collections & Indexes > Table calving\_records > notes Attribute

127. Database Schema Tables, Collections & Indexes > Table calving\_records > firebase\_synced System Flag Attribute

128. Database Schema Tables, Collections & Indexes > Table calving\_records > created\_at ISO Timestamp Attribute

129. Database Schema Tables, Collections & Indexes > Table calving\_records > updated\_at ISO Timestamp Attribute

130. Database Schema Tables, Collections & Indexes > Table calf\_details > calf\_detail\_id Primary Key Attribute

131. Database Schema Tables, Collections & Indexes > Table calf\_details > calving\_id Foreign Key Attribute

132. Database Schema Tables, Collections & Indexes > Table calf\_details > calf\_animal\_id Foreign Key Attribute

133. Database Schema Tables, Collections & Indexes > Table calf\_details > farmer\_id Foreign Key Attribute

134. Database Schema Tables, Collections & Indexes > Table calf\_details > gender Attribute 135. Database Schema Tables, Collections & Indexes > Table calf\_details > birth\_status

Attribute 136. Database Schema Tables, Collections & Indexes > Table calf\_details > birth\_weight\_kg

Attribute 137. Database Schema Tables, Collections & Indexes > Table calf\_details > firebase\_synced

System Flag Attribute 138. Database Schema Tables, Collections & Indexes > Table calf\_details > created\_at ISO

Timestamp Attribute 139. Database Schema Tables, Collections & Indexes > Table calf\_details > updated\_at ISO

Timestamp Attribute 140. Database Schema Tables, Collections & Indexes > Table vaccinations > vaccination\_id

Primary Key Attribute 141. Database Schema Tables, Collections & Indexes > Table vaccinations > animal\_id

Foreign Key Attribute

142. Database Schema Tables, Collections & Indexes > Table vaccinations > farmer\_id Foreign Key Attribute

143. Database Schema Tables, Collections & Indexes > Table vaccinations > vaccination\_date Attribute

144. Database Schema Tables, Collections & Indexes > Table vaccinations > vaccine\_name Attribute

145. Database Schema Tables, Collections & Indexes > Table vaccinations > repeat\_interval\_days Attribute

146. Database Schema Tables, Collections & Indexes > Table vaccinations > next\_due\_date Attribute

147. Database Schema Tables, Collections & Indexes > Table vaccinations > vaccine\_company Attribute

148. Database Schema Tables, Collections & Indexes > Table vaccinations > batch\_number Attribute

149. Database Schema Tables, Collections & Indexes > Table vaccinations > cost Attribute 150. Database Schema Tables, Collections & Indexes > Table vaccinations >

administered\_by Attribute 151. Database Schema Tables, Collections & Indexes > Table vaccinations >

adverse\_reaction Attribute 152. Database Schema Tables, Collections & Indexes > Table vaccinations > is\_dismissed

Attribute 153. Database Schema Tables, Collections & Indexes > Table vaccinations > firebase\_synced

System Flag Attribute 154. Database Schema Tables, Collections & Indexes > Table vaccinations > created\_at ISO

Timestamp Attribute 155. Database Schema Tables, Collections & Indexes > Table vaccinations > updated\_at ISO

Timestamp Attribute 156. Database Schema Tables, Collections & Indexes > Table dewormings > deworming\_id

Primary Key Attribute 157. Database Schema Tables, Collections & Indexes > Table dewormings > animal\_id

Foreign Key Attribute 158. Database Schema Tables, Collections & Indexes > Table dewormings > farmer\_id

Foreign Key Attribute 159. Database Schema Tables, Collections & Indexes > Table dewormings > deworming\_date

Attribute 160. Database Schema Tables, Collections & Indexes > Table dewormings > medicine\_name

Attribute 161. Database Schema Tables, Collections & Indexes > Table dewormings >

medicine\_company Attribute 162. Database Schema Tables, Collections & Indexes > Table dewormings > dosage Attribute 163. Database Schema Tables, Collections & Indexes > Table dewormings > dosage\_units

Attribute 164. Database Schema Tables, Collections & Indexes > Table dewormings > route Attribute

165. Database Schema Tables, Collections & Indexes > Table dewormings > repeat\_interval\_days Attribute

166. Database Schema Tables, Collections & Indexes > Table dewormings > next\_due\_date Attribute

167. Database Schema Tables, Collections & Indexes > Table dewormings > milk\_withdrawal\_days Attribute

168. Database Schema Tables, Collections & Indexes > Table dewormings > meat\_withdrawal\_days Attribute

169. Database Schema Tables, Collections & Indexes > Table dewormings > milk\_safe\_date Attribute

170. Database Schema Tables, Collections & Indexes > Table dewormings > meat\_safe\_date Attribute

171. Database Schema Tables, Collections & Indexes > Table dewormings > cost Attribute 172. Database Schema Tables, Collections & Indexes > Table dewormings > administered\_by

Attribute 173. Database Schema Tables, Collections & Indexes > Table dewormings > firebase\_synced

System Flag Attribute 174. Database Schema Tables, Collections & Indexes > Table dewormings > created\_at ISO

Timestamp Attribute 175. Database Schema Tables, Collections & Indexes > Table dewormings > updated\_at ISO

Timestamp Attribute 176. Database Schema Tables, Collections & Indexes > Table dehornings > dehorning\_id

Primary Key Attribute 177. Database Schema Tables, Collections & Indexes > Table dehornings > animal\_id

Foreign Key Attribute 178. Database Schema Tables, Collections & Indexes > Table dehornings > farmer\_id

Foreign Key Attribute 179. Database Schema Tables, Collections & Indexes > Table dehornings > dehorning\_date

Attribute 180. Database Schema Tables, Collections & Indexes > Table dehornings > method Attribute 181. Database Schema Tables, Collections & Indexes > Table dehornings > age\_in\_days

Attribute 182. Database Schema Tables, Collections & Indexes > Table dehornings > performed\_by

Attribute 183. Database Schema Tables, Collections & Indexes > Table dehornings > cost Attribute 184. Database Schema Tables, Collections & Indexes > Table dehornings > complications

Attribute 185. Database Schema Tables, Collections & Indexes > Table dehornings >

complication\_details Attribute 186. Database Schema Tables, Collections & Indexes > Table dehornings > firebase\_synced

System Flag Attribute 187. Database Schema Tables, Collections & Indexes > Table dehornings > created\_at ISO

Timestamp Attribute

188. Database Schema Tables, Collections & Indexes > Table dehornings > updated\_at ISO Timestamp Attribute

189. Database Schema Tables, Collections & Indexes > Table health\_records > health\_id Primary Key Attribute

190. Database Schema Tables, Collections & Indexes > Table health\_records > animal\_id Foreign Key Attribute

191. Database Schema Tables, Collections & Indexes > Table health\_records > farmer\_id Foreign Key Attribute

192. Database Schema Tables, Collections & Indexes > Table health\_records > issue\_detected\_date Attribute

193. Database Schema Tables, Collections & Indexes > Table health\_records > issue\_type Attribute

194. Database Schema Tables, Collections & Indexes > Table health\_records > primary\_condition Attribute

195. Database Schema Tables, Collections & Indexes > Table health\_records > severity Attribute

196. Database Schema Tables, Collections & Indexes > Table health\_records > symptoms\_json Attribute

197. Database Schema Tables, Collections & Indexes > Table health\_records > vet\_consulted Attribute

198. Database Schema Tables, Collections & Indexes > Table health\_records > veterinarian\_name Attribute

199. Database Schema Tables, Collections & Indexes > Table health\_records > diagnosis Attribute

200. Database Schema Tables, Collections & Indexes > Table health\_records > treatment\_description Attribute

201. Database Schema Tables, Collections & Indexes > Table health\_records > medicine\_name Attribute

202. Database Schema Tables, Collections & Indexes > Table health\_records > dosage Attribute

203. Database Schema Tables, Collections & Indexes > Table health\_records > route Attribute

204. Database Schema Tables, Collections & Indexes > Table health\_records > duration Attribute

205. Database Schema Tables, Collections & Indexes > Table health\_records > milk\_withdrawal\_days Attribute

206. Database Schema Tables, Collections & Indexes > Table health\_records > meat\_withdrawal\_days Attribute

207. Database Schema Tables, Collections & Indexes > Table health\_records > milk\_safe\_date Attribute

208. Database Schema Tables, Collections & Indexes > Table health\_records > meat\_safe\_date Attribute

209. Database Schema Tables, Collections & Indexes > Table health\_records > treatment\_cost Attribute

210. Database Schema Tables, Collections & Indexes > Table health\_records > status Attribute

211. Database Schema Tables, Collections & Indexes > Table health\_records > follow\_up\_required Attribute

212. Database Schema Tables, Collections & Indexes > Table health\_records > follow\_up\_date Attribute

213. Database Schema Tables, Collections & Indexes > Table health\_records > firebase\_synced System Flag Attribute

214. Database Schema Tables, Collections & Indexes > Table health\_records > created\_at ISO Timestamp Attribute

215. Database Schema Tables, Collections & Indexes > Table health\_records > updated\_at ISO Timestamp Attribute

216. Database Schema Tables, Collections & Indexes > Table milk\_records > milk\_record\_id Primary Key Attribute

217. Database Schema Tables, Collections & Indexes > Table milk\_records > farmer\_id Foreign Key Attribute

218. Database Schema Tables, Collections & Indexes > Table milk\_records > period\_start\_date Attribute

219. Database Schema Tables, Collections & Indexes > Table milk\_records > period\_end\_date Attribute

220. Database Schema Tables, Collections & Indexes > Table milk\_records > total\_milk\_liters Attribute

221. Database Schema Tables, Collections & Indexes > Table milk\_records > average\_fat\_percentage Attribute

222. Database Schema Tables, Collections & Indexes > Table milk\_records > total\_money\_received Attribute

223. Database Schema Tables, Collections & Indexes > Table milk\_records > cooperative\_name Attribute

224. Database Schema Tables, Collections & Indexes > Table milk\_records > receipt\_number Attribute

225. Database Schema Tables, Collections & Indexes > Table milk\_records > receipt\_photo\_url Attribute

226. Database Schema Tables, Collections & Indexes > Table milk\_records > firebase\_synced System Flag Attribute

227. Database Schema Tables, Collections & Indexes > Table milk\_records > created\_at ISO Timestamp Attribute

228. Database Schema Tables, Collections & Indexes > Table milk\_records > updated\_at ISO Timestamp Attribute

229. Database Schema Tables, Collections & Indexes > Table financial\_transactions > transaction\_id Primary Key Attribute

230. Database Schema Tables, Collections & Indexes > Table financial\_transactions > farmer\_id Foreign Key Attribute

231. Database Schema Tables, Collections & Indexes > Table financial\_transactions > transaction\_type Attribute

232. Database Schema Tables, Collections & Indexes > Table financial\_transactions > transaction\_date Attribute

233. Database Schema Tables, Collections & Indexes > Table financial\_transactions > amount Attribute

234. Database Schema Tables, Collections & Indexes > Table financial\_transactions > main\_category Attribute

235. Database Schema Tables, Collections & Indexes > Table financial\_transactions > sub\_category Attribute

236. Database Schema Tables, Collections & Indexes > Table financial\_transactions > sub\_sub\_category Attribute

237. Database Schema Tables, Collections & Indexes > Table financial\_transactions > payment\_status Attribute

238. Database Schema Tables, Collections & Indexes > Table financial\_transactions > payment\_method Attribute

239. Database Schema Tables, Collections & Indexes > Table financial\_transactions > linked\_animal\_id Foreign Key Attribute

240. Database Schema Tables, Collections & Indexes > Table financial\_transactions > description Attribute

241. Database Schema Tables, Collections & Indexes > Table financial\_transactions > receipt\_photo\_url Attribute

242. Database Schema Tables, Collections & Indexes > Table financial\_transactions > is\_auto\_created System Flag Attribute

243. Database Schema Tables, Collections & Indexes > Table financial\_transactions > firebase\_synced System Flag Attribute

244. Database Schema Tables, Collections & Indexes > Table financial\_transactions > created\_at ISO Timestamp Attribute

245. Database Schema Tables, Collections & Indexes > Table financial\_transactions > updated\_at ISO Timestamp Attribute

246. Database Schema Tables, Collections & Indexes > Table alerts > alert\_id Primary Key Attribute

247. Database Schema Tables, Collections & Indexes > Table alerts > farmer\_id Foreign Key Attribute

248. Database Schema Tables, Collections & Indexes > Table alerts > animal\_id Foreign Key Attribute

249. Database Schema Tables, Collections & Indexes > Table alerts > alert\_type Attribute 250. Database Schema Tables, Collections & Indexes > Table alerts > priority\_color Attribute 251. Database Schema Tables, Collections & Indexes > Table alerts > due\_date Attribute 252. Database Schema Tables, Collections & Indexes > Table alerts > message Attribute 253. Database Schema Tables, Collections & Indexes > Table alerts > is\_dismissible Attribute 254. Database Schema Tables, Collections & Indexes > Table alerts > is\_dismissed Attribute 255. Database Schema Tables, Collections & Indexes > Table alerts > auto\_clear\_flag

Attribute 256. Database Schema Tables, Collections & Indexes > Table alerts > firebase\_synced

System Flag Attribute

257. Database Schema Tables, Collections & Indexes > Table alerts > created\_at ISO Timestamp Attribute

258. Database Schema Tables, Collections & Indexes > Table alerts > updated\_at ISO Timestamp Attribute

259. Database Schema Tables, Collections & Indexes > Table activity\_log > activity\_id Primary Key Attribute

260. Database Schema Tables, Collections & Indexes > Table activity\_log > farmer\_id Foreign Key Attribute

261. Database Schema Tables, Collections & Indexes > Table activity\_log > animal\_id Foreign Key Attribute

262. Database Schema Tables, Collections & Indexes > Table activity\_log > activity\_type Attribute

263. Database Schema Tables, Collections & Indexes > Table activity\_log > description Attribute

264. Database Schema Tables, Collections & Indexes > Table activity\_log > timestamp ISO Attribute

265. Database Schema Tables, Collections & Indexes > Table activity\_log > firebase\_synced System Flag Attribute

266. Database Schema Tables, Collections & Indexes > Firestore Compound Index > farmer\_id + created\_at Definition

267. Database Schema Tables, Collections & Indexes > Firestore Compound Index > farmer\_id + status Definition

268. Database Schema Tables, Collections & Indexes > Firestore Compound Index > farmer\_id + priority\_color + due\_date Definition

269. Field-First Design System & UI Components > Layout Component > Fixed Header Container (Height: 60px, Z-Index: 100)

270. Field-First Design System & UI Components > Header Component > Hamburger Navigation Drawer Trigger Icon

271. Field-First Design System & UI Components > Header Component > Dairy Sathi Application Logo & Brand Display

272. Field-First Design System & UI Components > Header Component > Global Search Overlay Trigger Icon Button

273. Field-First Design System & UI Components > Header Component > Alerts & Notifications Bell Icon Button

274. Field-First Design System & UI Components > Header Component > Notifications Unread Badge Count Overlay Component

275. Field-First Design System & UI Components > Header Component > App Settings Gear Navigation Icon Button

276. Field-First Design System & UI Components > Layout Component > Fixed Bottom Navigation Bar Container (Height: 56px)

277. Field-First Design System & UI Components > Bottom Nav Component > Home `Navigation Tab Button (🏠)`

278. Field-First Design System & UI Components > Bottom Nav Component > Events & `Timeline Tab Button (📅)`

279. Field-First Design System & UI Components > Bottom Nav Component > Finance `Dashboard Tab Button (💰)`

280. Field-First Design System & UI Components > Bottom Nav Component > Animals `Registry Tab Button (🐄)`

281. Field-First Design System & UI Components > Bottom Nav Component > AI Assistant `Chat Tab Button (🤖)`

282. Field-First Design System & UI Components > Bottom Nav Component > Active Alerts Badge Count Indicator

283. Field-First Design System & UI Components > Layout Component > Floating Action Button Container (Fixed Bottom-Right)

284. Field-First Design System & UI Components > FAB Action Item > Quick Action - Record `Heat (🔥)`

285. Field-First Design System & UI Components > FAB Action Item > Quick Action - Add `Insemination (💉)`

286. Field-First Design System & UI Components > FAB Action Item > Quick Action - Record `Calving (🐮)`

287. Field-First Design System & UI Components > FAB Action Item > Quick Action - Add `Deworming (🪱)`

288. Field-First Design System & UI Components > FAB Action Item > Quick Action - Add `Vaccination (💊)`

289. Field-First Design System & UI Components > FAB Action Item > Quick Action - Record `Dehorning (🔪)`

290. Field-First Design System & UI Components > FAB Action Item > Quick Action - Add `Health Record (🏥)`

291. Field-First Design System & UI Components > FAB Action Item > Quick Action - Add `New Animal (➕)`

292. Field-First Design System & UI Components > FAB Action Item > Quick Action - Add `Income (💰)`

293. Field-First Design System & UI Components > FAB Action Item > Quick Action - Add `Expense (💰)`

294. Field-First Design System & UI Components > FAB Action Item > Quick Action - Add `Milk Production Farm Level (🥛)`

295. Field-First Design System & UI Components > FAB Action Item > Quick Action - Add `Individual Animal Milk (🍼)`

296. Field-First Design System & UI Components > Navigation Drawer > Slide-In Menu Container (Width: 280px Mobile / 320px Tablet)

297. Field-First Design System & UI Components > Navigation Drawer Widget > Farm Profile Header Widget

298. Field-First Design System & UI Components > Navigation Drawer Item > Collapsible Section - Breeding Records

299. Field-First Design System & UI Components > Navigation Drawer Item > Collapsible Section - Health Records

300. Field-First Design System & UI Components > Navigation Drawer Item > Collapsible Section - Milk Production

301. Field-First Design System & UI Components > Navigation Drawer Item > Collapsible Section - Financial Management

302. Field-First Design System & UI Components > Navigation Drawer Item > Collapsible Section - Reports & Analytics

303. Field-First Design System & UI Components > Navigation Drawer Item > Collapsible Section - Knowledge & Best Practices

304. Field-First Design System & UI Components > Navigation Drawer Item > Collapsible Section - Settings

305. Field-First Design System & UI Components > Navigation Drawer Item > Collapsible Section - Help & Support

306. Field-First Design System & UI Components > Navigation Drawer Widget > Application Version & Legal Footer Panel

307. Field-First Design System & UI Components > Dashboard Section Widget > Herd Summary Metric Header Panel

308. Field-First Design System & UI Components > Dashboard Section Widget > Fertility Status 3x2 Grid Container

309. Field-First Design System & UI Components > Dashboard Widget > Fertility Card - Pregnant Status Widget

310. Field-First Design System & UI Components > Dashboard Widget > Fertility Card - Milking Status Widget

311. Field-First Design System & UI Components > Dashboard Widget > Fertility Card - Dry Status Widget

312. Field-First Design System & UI Components > Dashboard Widget > Fertility Card - Open Status Widget

313. Field-First Design System & UI Components > Dashboard Widget > Fertility Card - Barren Status Widget

314. Field-First Design System & UI Components > Dashboard Widget > Fertility Card - Heifer Status Widget

315. Field-First Design System & UI Components > Dashboard Section Widget > Top 6 Urgent Alerts Summary Panel

316. Field-First Design System & UI Components > Dashboard Section Widget > Recent 6 Activities Timeline Feed Widget

317. Field-First Design System & UI Components > Dashboard Section Widget > Quick Access Horizontal Scroll Button Bar

318. Field-First Design System & UI Components > Touch Target Design Token > Minimum Target Metric (44x44px / 48x48px Touch Area Container)

319. Field-First Design System & UI Components > Border Radius Scale Token > Small Badge Token (2px)

320. Field-First Design System & UI Components > Border Radius Scale Token > Card & Input Token (4px to 8px)

321. Field-First Design System & UI Components > Border Radius Scale Token > Modal & FAB Token (12px)

322. Field-First Design System & UI Components > Border Radius Scale Token > Circular Token (9999px)

323. Field-First Design System & UI Components > Color Token > Primary Blue (#2563EB) 324. Field-First Design System & UI Components > Color Token > Success / Income Green

(#10B981) 325. Field-First Design System & UI Components > Color Token > Error / Expense Red

(#EF4444) 326. Field-First Design System & UI Components > Color Token > Warning Orange

(#F59E0B) 327. Field-First Design System & UI Components > Color Token > Pending Yellow

(#FACC15) 328. Field-First Design System & UI Components > Color Token > High Priority Alert Red

(#DC2626) 329. Field-First Design System & UI Components > Color Token > Medium Priority Alert

Orange (#EA580C) 330. Field-First Design System & UI Components > Color Token > Low Priority Alert Yellow

(#CA8A04) 331. Field-First Design System & UI Components > Typography Token > Gujarati Script Font

(Noto Sans Gujarati) 332. Field-First Design System & UI Components > Typography Token > System UI

Sans-Serif Font (Inter) 333. Animal Master Registry & Lifecycle Engine > Form Field Component > Photo Upload

Container & Preview Canvas 334. Animal Master Registry & Lifecycle Engine > Form Field Component > Identity - Animal

Name Input Field (Primary ID) 335. Animal Master Registry & Lifecycle Engine > Form Field Component > Identity - Tag

Number Input Field (Secondary ID) 336. Animal Master Registry & Lifecycle Engine > Form Field Component > Identity - Date of

Birth Date Picker 337. Animal Master Registry & Lifecycle Engine > Form Field Component > Identity - Age

Group Selection Dropdown 338. Animal Master Registry & Lifecycle Engine > Form Field Component > Classification -

Species Selector Dropdown (Cow / Buffalo) 339. Animal Master Registry & Lifecycle Engine > Form Field Component > Classification -

Gender Selector Dropdown (Male / Female) 340. Animal Master Registry & Lifecycle Engine > Form Field Component > Classification -

Breed Text Input with Autocomplete 341. Animal Master Registry & Lifecycle Engine > Form Field Component > Classification -

Production Stage Multi-Select Chip Bar 342. Animal Master Registry & Lifecycle Engine > Form Field Component > Parentage -

Mother Tag Searchable Autocomplete Dropdown 343. Animal Master Registry & Lifecycle Engine > Form Field Component > Parentage -

Father Tag Searchable Autocomplete Dropdown 344. Animal Master Registry & Lifecycle Engine > Form Field Component > Origin - How

Obtained Selector Dropdown

345. Animal Master Registry & Lifecycle Engine > Form Section Component > Purchase Details Conditional Form Container

346. Animal Master Registry & Lifecycle Engine > Form Field Component > Purchase Details - Purchase Price Input (Rupee Prefix)

347. Animal Master Registry & Lifecycle Engine > Form Field Component > Purchase Details - Purchase Date Picker

348. Animal Master Registry & Lifecycle Engine > Form Field Component > Purchase Details - Purchased From Vendor Input

349. Animal Master Registry & Lifecycle Engine > Form Section Component > Lactation History Conditional Form Container

350. Animal Master Registry & Lifecycle Engine > Form Field Component > Lactation History - Lactation Number Stepper/Input

351. Animal Master Registry & Lifecycle Engine > Form Field Component > Lactation History - Last Calving Date Picker

352. Animal Master Registry & Lifecycle Engine > Form Field Component > Additional Details - Weight (kg) Input

353. Animal Master Registry & Lifecycle Engine > Form Field Component > Additional Details - Weighing Date Picker

354. Animal Master Registry & Lifecycle Engine > Form Field Component > Additional Details - Notes Multi-Line Textarea

355. Animal Master Registry & Lifecycle Engine > Value Option > Species Option - Cow 356. Animal Master Registry & Lifecycle Engine > Value Option > Species Option - Buffalo 357. Animal Master Registry & Lifecycle Engine > Value Option > Gender Option - Male 358. Animal Master Registry & Lifecycle Engine > Value Option > Gender Option - Female 359. Animal Master Registry & Lifecycle Engine > Value Option > Age Category - Calf (0-6

months) 360. Animal Master Registry & Lifecycle Engine > Value Option > Age Category - Weaner

(7-12 months) 361. Animal Master Registry & Lifecycle Engine > Value Option > Age Category - Heifer (13+

months uncalved) 362. Animal Master Registry & Lifecycle Engine > Value Option > Age Category - Adult Cow /

Buffalo (Calved) 363. Animal Master Registry & Lifecycle Engine > Value Option > Age Category - Bull (Adult

male) 364. Animal Master Registry & Lifecycle Engine > Status Flag Component > Animal Master

Status - Active Flag 365. Animal Master Registry & Lifecycle Engine > Status Flag Component > Animal Master

Status - Sold Flag 366. Animal Master Registry & Lifecycle Engine > Status Flag Component > Animal Master

Status - Deceased Flag 367. Animal Master Registry & Lifecycle Engine > Lifecycle Rule Engine > Age Category

Auto-Calculation Engine Trigger 368. Animal Master Registry & Lifecycle Engine > Lifecycle Rule Engine > Post-Calving

Production Stage Transition Trigger

369. Animal Master Registry & Lifecycle Engine > Lifecycle Rule Engine > Heifer-to-Adult Category Upgrade Trigger

370. Animal Master Registry & Lifecycle Engine > Lifecycle Rule Engine > Purchase-to-Expense Auto-Creation Financial Hook

371. Breeding & Reproduction Subsystem > Form Component > Heat Observation Register Input Form Container

372. Breeding & Reproduction Subsystem > Form Control > Heat Intensity Radio Selector (Weak / Moderate / Strong)

373. Breeding & Reproduction Subsystem > Symptom Checkbox Component > Heat Symptom - Mounting Other Animals

374. Breeding & Reproduction Subsystem > Symptom Checkbox Component > Heat Symptom - Being Mounted By Others

375. Breeding & Reproduction Subsystem > Symptom Checkbox Component > Heat Symptom - Restlessness / Agitation

376. Breeding & Reproduction Subsystem > Symptom Checkbox Component > Heat Symptom - Clear / Bloody Mucus Discharge

377. Breeding & Reproduction Subsystem > Symptom Checkbox Component > Heat Symptom - Bellowing / Vocalization

378. Breeding & Reproduction Subsystem > Symptom Checkbox Component > Heat Symptom - Reduced Appetite

379. Breeding & Reproduction Subsystem > Symptom Checkbox Component > Heat Symptom - Swollen Vulva

380. Breeding & Reproduction Subsystem > Symptom Checkbox Component > Heat Symptom - Tail Raising

381. Breeding & Reproduction Subsystem > Symptom Checkbox Component > Heat Symptom - Decreased Milk Production

382. Breeding & Reproduction Subsystem > Symptom Checkbox Component > Heat Symptom - Other Custom Symptom

383. Breeding & Reproduction Subsystem > Calculation Engine > Weighted Heat Intensity Cycle Prediction Algorithm Variable (Strong = 1.5x)

384. Breeding & Reproduction Subsystem > Calculation Engine > Weighted Heat Intensity Cycle Prediction Algorithm Variable (Weak = 0.7x)

385. Breeding & Reproduction Subsystem > Calculation Engine > Weighted Heat Intensity Cycle Prediction Algorithm Variable (Default Cycle = 21 Days)

386. Breeding & Reproduction Subsystem > Calculation Engine > Weighted Heat Intensity Cycle Prediction Algorithm Variable (History Window = 3-5 Cycles)

387. Breeding & Reproduction Subsystem > Form Component > AI Service Entry Form Container

388. Breeding & Reproduction Subsystem > Form Field > AI - Semen Company Text Input with Autocomplete

389. Breeding & Reproduction Subsystem > Form Field > AI - Bull Name Text Input 390. Breeding & Reproduction Subsystem > Form Field > AI - Bull Tag Number Text Input 391. Breeding & Reproduction Subsystem > Form Field > AI - Bull Breed Dropdown Input

392. Breeding & Reproduction Subsystem > Form Field > AI - AI Technician Name Input with Autocomplete

393. Breeding & Reproduction Subsystem > Form Field > AI - Service Cost Currency Input Field

394. Breeding & Reproduction Subsystem > Selection Control > PD Test Result Selector - Positive (Pregnant)

395. Breeding & Reproduction Subsystem > Selection Control > PD Test Result Selector - Negative (Not Pregnant)

396. Breeding & Reproduction Subsystem > Selection Control > PD Test Result Selector - Pending

397. Breeding & Reproduction Subsystem > Selection Control > PD Test Result Selector - Not Done

398. Breeding & Reproduction Subsystem > Form Control > PD Test Method Dropdown (Rectal Palpation / Ultrasound / Blood Test)

399. Breeding & Reproduction Subsystem > Form Component > Calving Record Entry Form Container

400. Breeding & Reproduction Subsystem > Toggle Control > Calving Record - Number of Calves Toggle (Single / Twin)

401. Breeding & Reproduction Subsystem > Form Panel Component > Twin Calves Dual Form Section Panel (Calf 1 & Calf 2)

402. Breeding & Reproduction Subsystem > Form Field > Calving Record - Calving Time Input

403. Breeding & Reproduction Subsystem > Selection Control > Calving Record - Per Calf Gender Selector

404. Breeding & Reproduction Subsystem > Selection Control > Calving Record - Per Calf Birth Status Selector

405. Breeding & Reproduction Subsystem > Selection Control > Calving Record - Calving Ease Selector (Normal / Difficult / Assisted / Caesarean)

406. Breeding & Reproduction Subsystem > Form Field > Calving Record - Per Calf Birth Weight (kg) Input

407. Breeding & Reproduction Subsystem > Form Field > Calving Record - Veterinary Cost Currency Input

408. Breeding & Reproduction Subsystem > Selection Control > Calving Record - Mother Condition Selector (Excellent / Good / Fair / Needs Attention)

409. Breeding & Reproduction Subsystem > Toggle Control > Calving Record - Placenta Expelled Tracking Toggle

410. Breeding & Reproduction Subsystem > Form Field > Calving Record - Placenta Expelled Time Input

411. Breeding & Reproduction Subsystem > Toggle Control > Calving Record - Colostrum Fed Tracking Toggle

412. Breeding & Reproduction Subsystem > Form Field > Calving Record - Colostrum Fed Time & Volume Input

413. Breeding & Reproduction Subsystem > Lifecycle Trigger > Heat Return Auto-Fail Previous AI Trigger (18+ Days Return)

414. Breeding & Reproduction Subsystem > Lifecycle Trigger > Repeat Breeder Auto-Alert Trigger (3x Consecutive Failed AIs)

415. Veterinary Health & Food Safety Lock > Selection Component > Predefined Vaccine Selector - FMDV (Foot & Mouth Disease)

416. Veterinary Health & Food Safety Lock > Selection Component > Predefined Vaccine Selector - HS (Hemorrhagic Septicemia)

417. Veterinary Health & Food Safety Lock > Selection Component > Predefined Vaccine Selector - Anthrax

418. Veterinary Health & Food Safety Lock > Selection Component > Predefined Vaccine Selector - Theileriosis

419. Veterinary Health & Food Safety Lock > Selection Component > Predefined Vaccine Selector - Brucellosis

420. Veterinary Health & Food Safety Lock > Selection Component > Predefined Vaccine Selector - Black Quarter (BQ)

421. Veterinary Health & Food Safety Lock > Selection Component > Predefined Vaccine Selector - Rabies

422. Veterinary Health & Food Safety Lock > Form Field > Custom Vaccine Name Input 423. Veterinary Health & Food Safety Lock > Form Component > Vaccination Record Input

Form Container 424. Veterinary Health & Food Safety Lock > Form Panel > Batch Vaccination Multi-Select

Entry Panel 425. Veterinary Health & Food Safety Lock > Schedule Interval Item > Calf Deworming

Schedule Interval - 15 Days Post-Birth 426. Veterinary Health & Food Safety Lock > Schedule Interval Item > Calf Deworming

Schedule Interval - 30 Days Post-Birth 427. Veterinary Health & Food Safety Lock > Schedule Interval Item > Calf Deworming

Schedule Interval - 60 Days Post-Birth 428. Veterinary Health & Food Safety Lock > Schedule Interval Item > Calf Deworming

Schedule Interval - 90 Days Post-Birth 429. Veterinary Health & Food Safety Lock > Schedule Interval Item > Calf Deworming

Schedule Interval - 120 Days Post-Birth 430. Veterinary Health & Food Safety Lock > Schedule Interval Item > Calf Deworming

Schedule Interval - 150 Days Post-Birth 431. Veterinary Health & Food Safety Lock > Schedule Interval Item > Calf Deworming

Schedule Interval - 180 Days Post-Birth 432. Veterinary Health & Food Safety Lock > Schedule Interval Item > Adult Deworming

Repeat Interval (90-120 Days) 433. Veterinary Health & Food Safety Lock > Dropdown Control > Deworming Administration

Route (Oral Drench / Oral Paste / Injectable / Pour-on / Bolus) 434. Veterinary Health & Food Safety Lock > Dropdown Control > Deworming Dosage Unit

Selector (ml / tablets / cc / mg) 435. Veterinary Health & Food Safety Lock > Form Component > Deworming Record Input

Form Container

436. Veterinary Health & Food Safety Lock > Indicator Widget > Dehorning Optimal Window Indicator (28-56 Days / 4-8 Weeks)

437. Veterinary Health & Food Safety Lock > Indicator Widget > Dehorning Acceptable Window Indicator (57-84 Days / 8-12 Weeks)

438. Veterinary Health & Food Safety Lock > Indicator Widget > Dehorning Suboptimal Window Indicator (85-150 Days / 12 Weeks-5 Months)

439. Veterinary Health & Food Safety Lock > Form Component > Dehorning Record Input Form Container (Cow Calves Only)

440. Veterinary Health & Food Safety Lock > Form Component > Health / Treatment Issue Input Form Container

441. Veterinary Health & Food Safety Lock > Selection Control > Health Issue Type Selector (Illness/Disease / Injury / Routine Check)

442. Veterinary Health & Food Safety Lock > Autocomplete Input > Primary Symptom / Condition Text Input

443. Veterinary Health & Food Safety Lock > Selection Control > Health Severity Rating Selector - Mild

444. Veterinary Health & Food Safety Lock > Selection Control > Health Severity Rating Selector - Moderate

445. Veterinary Health & Food Safety Lock > Selection Control > Health Severity Rating Selector - Severe

446. Veterinary Health & Food Safety Lock > Checkbox Component > Secondary Symptom Checkbox - Fever / High Temperature

447. Veterinary Health & Food Safety Lock > Checkbox Component > Secondary Symptom Checkbox - Loss of Appetite

448. Veterinary Health & Food Safety Lock > Checkbox Component > Secondary Symptom Checkbox - Reduced Milk Production

449. Veterinary Health & Food Safety Lock > Checkbox Component > Secondary Symptom Checkbox - Lethargy / Weakness

450. Veterinary Health & Food Safety Lock > Checkbox Component > Secondary Symptom Checkbox - Swollen / Inflammation

451. Veterinary Health & Food Safety Lock > Checkbox Component > Secondary Symptom Checkbox - Discharge (Nasal/Eye/Vaginal)

452. Veterinary Health & Food Safety Lock > Checkbox Component > Secondary Symptom Checkbox - Coughing / Breathing Difficulty

453. Veterinary Health & Food Safety Lock > Checkbox Component > Secondary Symptom Checkbox - Diarrhea / Loose Stool

454. Veterinary Health & Food Safety Lock > Checkbox Component > Secondary Symptom Checkbox - Limping / Lameness

455. Veterinary Health & Food Safety Lock > Checkbox Component > Secondary Symptom Checkbox - Other Symptoms

456. Veterinary Health & Food Safety Lock > Selection Control > Health Status Selector - Under Treatment

457. Veterinary Health & Food Safety Lock > Selection Control > Health Status Selector - Recovering

458. Veterinary Health & Food Safety Lock > Selection Control > Health Status Selector - Recovered

459. Veterinary Health & Food Safety Lock > Selection Control > Health Status Selector - Chronic / Ongoing

460. Veterinary Health & Food Safety Lock > Autocomplete Input > Veterinarian Name Input 461. Veterinary Health & Food Safety Lock > Calculation Engine > Milk Safe Date

Auto-Calculator (Issue Date + Milk Withdrawal Days) 462. Veterinary Health & Food Safety Lock > Calculation Engine > Meat Safe Date

Auto-Calculator (Issue Date + Meat Withdrawal Days) 463. Veterinary Health & Food Safety Lock > UI Banner Component > Active Milk Withdrawal

Safety Warning Banner 464. Veterinary Health & Food Safety Lock > Safety Lock Component > Active Withdrawal

Milk Sale Block Flag & Override Warning Dialog 465. Milk Production Core & Sold-First Engine > Selection Control > Bi-Monthly Milk

Recording Period 1 Selector (1st - 15th) 466. Milk Production Core & Sold-First Engine > Selection Control > Bi-Monthly Milk

Recording Period 2 Selector (16th - Month-End) 467. Milk Production Core & Sold-First Engine > Form Field > Total Combined Milk Liters

Input Field 468. Milk Production Core & Sold-First Engine > Form Field > Average Fat Percentage Input

Field 469. Milk Production Core & Sold-First Engine > Form Field > Total Payment Received (₹)

Input Field 470. Milk Production Core & Sold-First Engine > Dropdown Control > Cooperative Name

Selector (Banas Dairy / Amul / Dudhsagar / Sabarkantha / Other) 471. Milk Production Core & Sold-First Engine > Form Field > Cooperative Receipt Number

Input Field 472. Milk Production Core & Sold-First Engine > Media Upload Component > Receipt Photo

Attachment Container 473. Milk Production Core & Sold-First Engine > Calculation Trigger > Bi-Monthly Milk

Payment Auto-Calculated Rate Display 474. Milk Production Core & Sold-First Engine > Financial Hook > Milk Income Transaction

Auto-Creation Trigger 475. Milk Production Core & Sold-First Engine > Form Component > Optional Individual

Animal Daily Milk Tracking Form Container 476. Financial Ledger & Expense/Income Taxonomy > UI Tab Component > Financial

Transaction Type Toggle - Expense 477. Financial Ledger & Expense/Income Taxonomy > UI Tab Component > Financial

Transaction Type Toggle - Income 478. Financial Ledger & Expense/Income Taxonomy > UI Tab Component > Financial

Transaction Type Toggle - Debt/Loan 479. Financial Ledger & Expense/Income Taxonomy > Form Field > Transaction Date Picker 480. Financial Ledger & Expense/Income Taxonomy > Form Field > Transaction Amount

Currency Input Field

481. Financial Ledger & Expense/Income Taxonomy > Navigation Screen > Hierarchical Category Selector Screen

482. Financial Ledger & Expense/Income Taxonomy > Dropdown Control > Payment Status Selector - Completed

483. Financial Ledger & Expense/Income Taxonomy > Dropdown Control > Payment Status Selector - Pending

484. Financial Ledger & Expense/Income Taxonomy > Dropdown Control > Payment Method Selector - Cash

485. Financial Ledger & Expense/Income Taxonomy > Dropdown Control > Payment Method Selector - Bank Transfer

486. Financial Ledger & Expense/Income Taxonomy > Dropdown Control > Payment Method Selector - Cheque

487. Financial Ledger & Expense/Income Taxonomy > Dropdown Control > Payment Method Selector - Digital UPI

488. Financial Ledger & Expense/Income Taxonomy > Dropdown Control > Payment Method Selector - Card

489. Financial Ledger & Expense/Income Taxonomy > Search Component > Linked Animal Search Dropdown Container

490. Financial Ledger & Expense/Income Taxonomy > Form Field > Transaction Description Text Area

491. Financial Ledger & Expense/Income Taxonomy > Media Upload Component > Transaction Receipt Photo Attachment Trigger

492. Financial Ledger & Expense/Income Taxonomy > Financial Auto-Hook > Vaccination Cost Auto-Linked Expense Creation Trigger

493. Financial Ledger & Expense/Income Taxonomy > Financial Auto-Hook > Deworming Cost Auto-Linked Expense Creation Trigger

494. Financial Ledger & Expense/Income Taxonomy > Financial Auto-Hook > AI Service Cost Auto-Linked Expense Creation Trigger

495. Financial Ledger & Expense/Income Taxonomy > Financial Auto-Hook > Treatment Cost Auto-Linked Expense Creation Trigger

496. Financial Ledger & Expense/Income Taxonomy > Financial Auto-Hook > Animal Purchase Cost Auto-Linked Expense Creation Trigger

497. Financial Ledger & Expense/Income Taxonomy > Financial Auto-Hook > Animal Sale Price Auto-Linked Income Creation Trigger

498. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Expense > Animal Acquisition > Cow Purchase

499. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Expense > Animal Acquisition > Buffalo Purchase

500. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Expense > Animal Acquisition > Heifer Purchase

501. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Expense > Animal Acquisition > Bull Purchase

502. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Expense > Animal Acquisition > Calf Purchase

503. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Expense > Animal Acquisition > Animal Transportation Cost

504. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Expense > Feed & Fodder > Green Fodder > Maize (Corn)

505. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Expense > Feed & Fodder > Green Fodder > Sorghum (Jowar)

506. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Expense > Feed & Fodder > Green Fodder > Berseem (Lucerne)

507. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Expense > Feed & Fodder > Green Fodder > Napier Grass

508. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Expense > Feed & Fodder > Green Fodder > Other Green Fodder

509. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Expense > Feed & Fodder > Dry Fodder > Wheat Straw

510. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Expense > Feed & Fodder > Dry Fodder > Rice Straw

511. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Expense > Feed & Fodder > Dry Fodder > Groundnut Hay

512. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Expense > Feed & Fodder > Dry Fodder > Sorghum Stalks

513. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Expense > Feed & Fodder > Dry Fodder > Other Dry Fodder

514. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Expense > Feed & Fodder > Concentrate Feed > Cattle Feed Pellets

515. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Expense > Feed & Fodder > Concentrate Feed > Cotton Seed Cake

516. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Expense > Feed & Fodder > Concentrate Feed > Groundnut Cake

517. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Expense > Feed & Fodder > Concentrate Feed > Soybean Meal

518. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Expense > Feed & Fodder > Concentrate Feed > Maize (Grain)

519. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Expense > Feed & Fodder > Concentrate Feed > Wheat Bran

520. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Expense > Feed & Fodder > Concentrate Feed > Rice Bran

521. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Expense > Feed & Fodder > Concentrate Feed > Mineral Mixture

522. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Expense > Feed & Fodder > Silage

523. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Expense > Feed & Fodder > Feed Supplements > Calcium Supplements

524. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Expense > Feed & Fodder > Feed Supplements > Vitamins

525. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Expense > Feed & Fodder > Feed Supplements > Growth Promoters

526. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Expense > Veterinary & Health > Vaccination

527. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Expense > Veterinary & Health > Deworming

528. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Expense > Veterinary & Health > Treatment & Medicine > Antibiotics

529. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Expense > Veterinary & Health > Treatment & Medicine > Pain Relievers

530. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Expense > Veterinary & Health > Treatment & Medicine > Fever Medicine

531. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Expense > Veterinary & Health > Treatment & Medicine > Mastitis Treatment

532. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Expense > Veterinary & Health > Treatment & Medicine > Digestive Medicine

533. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Expense > Veterinary & Health > Treatment & Medicine > Wound Care

534. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Expense > Veterinary & Health > Treatment & Medicine > Other Medicine

535. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Expense > Veterinary & Health > Artificial Insemination > AI Service Fee

536. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Expense > Veterinary & Health > Artificial Insemination > Semen Cost

537. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Expense > Veterinary & Health > Pregnancy Detection

538. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Expense > Veterinary & Health > Doctor Visit Fee

539. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Expense > Veterinary & Health > Surgery / Operation

540. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Expense > Veterinary & Health > Emergency Treatment

541. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Expense > Veterinary & Health > Dehorning

542. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Expense > Veterinary & Health > Castration

543. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Expense > Labor & Wages > Permanent Staff Salary > Cattle Caretaker

544. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Expense > Labor & Wages > Permanent Staff Salary > Milking Staff

545. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Expense > Labor & Wages > Permanent Staff Salary > Cleaning Staff

546. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Expense > Labor & Wages > Temporary / Daily Wage Labor

547. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Expense > Labor & Wages > Seasonal Labor

548. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Expense > Labor & Wages > Family Labor

549. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Expense > Labor & Wages > Bonus / Incentives

550. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Expense > Utilities > Electricity Bill

551. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Expense > Utilities > Water Bill

552. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Expense > Utilities > Diesel / Fuel > Generator Diesel

553. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Expense > Utilities > Diesel / Fuel > Tractor / Vehicle Fuel

554. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Expense > Utilities > Diesel / Fuel > Water Pump Diesel

555. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Expense > Utilities > LPG / Gas

556. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Expense > Equipment & Machinery > Milking Equipment > Milking Machine

557. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Expense > Equipment & Machinery > Milking Equipment > Milk Cans / Containers

558. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Expense > Equipment & Machinery > Milking Equipment > Milk Cooling Tank

559. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Expense > Equipment & Machinery > Farm Equipment > Chaff Cutter

560. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Expense > Equipment & Machinery > Farm Equipment > Fodder Grinder

561. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Expense > Equipment & Machinery > Farm Equipment > Water Pump

562. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Expense > Equipment & Machinery > Farm Equipment > Generator

563. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Expense > Equipment & Machinery > Farm Equipment > Weighing Scale

564. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Expense > Equipment & Machinery > Vehicles > Tractor

565. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Expense > Equipment & Machinery > Vehicles > Trolley / Cart

566. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Expense > Equipment & Machinery > Vehicles > Motorcycle / Bicycle

567. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Expense > Equipment & Machinery > Tools & Accessories > Ropes & Chains

568. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Expense > Equipment & Machinery > Tools & Accessories > Buckets & Drums

569. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Expense > Equipment & Machinery > Tools & Accessories > Cleaning Tools

570. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Expense > Equipment & Machinery > Tools & Accessories > Other Tools

571. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Expense > Equipment & Machinery > Equipment Maintenance & Repair

572. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Expense > Infrastructure & Shed > Shed Construction / Renovation > Cattle Shed

573. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Expense > Infrastructure & Shed > Shed Construction / Renovation > Calf Shed

574. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Expense > Infrastructure & Shed > Shed Construction / Renovation > Bull Shed

575. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Expense > Infrastructure & Shed > Shed Construction / Renovation > Isolation / Sick Pen

576. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Expense > Infrastructure & Shed > Shed Maintenance > Roof Repair

577. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Expense > Infrastructure & Shed > Shed Maintenance > Floor Repair

578. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Expense > Infrastructure & Shed > Shed Maintenance > Wall Repair

579. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Expense > Infrastructure & Shed > Shed Maintenance > Door / Gate Repair

580. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Expense > Infrastructure & Shed > Flooring Materials > Cement

581. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Expense > Infrastructure & Shed > Flooring Materials > Bricks

582. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Expense > Infrastructure & Shed > Flooring Materials > Rubber Mats

583. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Expense > Infrastructure & Shed > Roofing Materials > Tin Sheets

584. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Expense > Infrastructure & Shed > Roofing Materials > Asbestos

585. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Expense > Infrastructure & Shed > Roofing Materials > Tarpaulin

586. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Expense > Infrastructure & Shed > Fencing & Boundary

587. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Expense > Infrastructure & Shed > Drainage System

588. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Expense > Infrastructure & Shed > Ventilation / Fans

589. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Expense > Infrastructure & Shed > Lighting Installation

590. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Expense > Infrastructure & Shed > Fodder Storage Facility

591. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Expense > Hygiene & Sanitation > Cleaning Supplies > Disinfectants

592. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Expense > Hygiene & Sanitation > Cleaning Supplies > Detergents / Soap

593. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Expense > Hygiene & Sanitation > Cleaning Supplies > Brushes & Brooms

594. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Expense > Hygiene & Sanitation > Cleaning Supplies > Buckets & Mugs

595. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Expense > Hygiene & Sanitation > Waste Management > Manure Removal

596. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Expense > Hygiene & Sanitation > Waste Management > Waste Disposal

597. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Expense > Hygiene & Sanitation > Fly / Pest Control > Insecticides

598. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Expense > Hygiene & Sanitation > Fly / Pest Control > Mosquito Nets

599. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Expense > Hygiene & Sanitation > Fly / Pest Control > Pest Control Service

600. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Expense > Hygiene & Sanitation > Personal Protective Equipment > Gloves

601. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Expense > Hygiene & Sanitation > Personal Protective Equipment > Boots

602. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Expense > Hygiene & Sanitation > Personal Protective Equipment > Aprons

603. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Expense > Milk Production & Handling > Milk Collection Equipment

604. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Expense > Milk Production & Handling > Milk Quality Testing Kit

605. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Expense > Milk Production & Handling > Milk Transportation Cost

606. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Expense > Milk Production & Handling > Milk Can Rental

607. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Expense > Milk Production & Handling > Cooling / Refrigeration Cost

608. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Expense > Breeding & Reproduction > Bull Maintenance > Bull Feed

609. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Expense > Breeding & Reproduction > Bull Maintenance > Bull Healthcare

610. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Expense > Breeding & Reproduction > Pregnancy Care > Pregnancy Supplements

611. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Expense > Breeding & Reproduction > Pregnancy Care > Dry Period Feed

612. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Expense > Breeding & Reproduction > Calving Assistance

613. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Expense > Breeding & Reproduction > Calf Care > Colostrum Supplements

614. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Expense > Breeding & Reproduction > Calf Care > Calf Starter Feed

615. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Expense > Breeding & Reproduction > Calf Care > Calf Health Products

616. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Expense > Insurance & Registration > Cattle Insurance Premium

617. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Expense > Insurance & Registration > Farm Insurance

618. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Expense > Insurance & Registration > Animal Registration Fee

619. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Expense > Insurance & Registration > Health Certificate Fee

620. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Expense > Insurance & Registration > Tag / Identification Cost

621. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Expense > Administrative & Misc > Record Books / Stationery

622. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Expense > Administrative & Misc > Phone / Internet Bill

623. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Expense > Administrative & Misc > Bank Charges

624. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Expense > Administrative & Misc > Loan Interest Payment

625. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Expense > Administrative & Misc > Professional Consultation > Veterinary Consultant

626. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Expense > Administrative & Misc > Professional Consultation > Nutritionist Consultant

627. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Expense > Administrative & Misc > Professional Consultation > Farm Management Advisor

628. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Expense > Administrative & Misc > Training & Education > Workshop / Seminar Fee

629. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Expense > Administrative & Misc > Training & Education > Training Materials

630. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Expense > Administrative & Misc > Marketing & Advertising

631. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Expense > Administrative & Misc > Transportation General

632. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Expense > Administrative & Misc > Packaging Materials

633. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Expense > Administrative & Misc > Other Miscellaneous

634. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Income > Milk Sales > Dairy Cooperative Sale > Cow Milk

635. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Income > Milk Sales > Dairy Cooperative Sale > Buffalo Milk

636. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Income > Milk Sales > Dairy Cooperative Sale > Mixed Milk

637. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Income > Milk Sales > Direct Customer Sale

638. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Income > Milk Sales > Hotel / Restaurant Sale

639. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Income > Milk Sales > Sweet Shop Sale

640. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Income > Milk Sales > Milk Product Sale > Ghee (Clarified Butter)

641. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Income > Milk Sales > Milk Product Sale > Curd / Yogurt

642. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Income > Milk Sales > Milk Product Sale > Paneer (Cottage Cheese)

643. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Income > Milk Sales > Milk Product Sale > Buttermilk

644. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Income > Milk Sales > Milk Product Sale > Other Dairy Products

645. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Income > Animal Sales > Cow Sale

646. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Income > Animal Sales > Buffalo Sale

647. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Income > Animal Sales > Bull Sale

648. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Income > Animal Sales > Heifer Sale

649. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Income > Animal Sales > Male Calf Sale

650. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Income > Animal Sales > Female Calf Sale

651. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Income > Animal Sales > Culled / Old Animal Sale

652. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Income > Animal Sales > Pregnant Animal Sale

653. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Income > Manure & By-Products > Fresh Manure Sale

654. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Income > Manure & By-Products > Composted Manure Sale

655. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Income > Manure & By-Products > Vermicompost Sale

656. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Income > Manure & By-Products > Biogas Production

657. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Income > Manure & By-Products > Urine Sale

658. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Income > Fodder Sales > Green Fodder Sale

659. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Income > Fodder Sales > Dry Fodder Sale

660. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Income > Fodder Sales > Hay Bales Sale

661. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Income > Fodder Sales > Silage Sale

662. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Income > Subsidies & Schemes > Breeding Subsidy

663. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Income > Subsidies & Schemes > Insurance Claim

664. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Income > Subsidies & Schemes > Equipment Subsidy

665. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Income > Subsidies & Schemes > Loan Subsidy / Interest Subsidy

666. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Income > Subsidies & Schemes > Training Grant

667. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Income > Subsidies & Schemes > Other Government Benefit

668. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Income > Competitions & Prizes > Cattle Show Prize

669. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Income > Competitions & Prizes > Milk Quality Award

670. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Income > Competitions & Prizes > Farm Competition Prize

671. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Income > Competitions & Prizes > Recognition / Certificate

672. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Income > Other Income > Animal Rental Bull

673. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Income > Other Income > Farm Visit / Tourism

674. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Income > Other Income > Consultation Fee

675. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Income > Other Income > Equipment Rental

676. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Income > Other Income > Land Rental

677. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Income > Other Income > Miscellaneous Income

678. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Debt/Loan > Loan Taken > Bank Loan > Kisan Credit Card (KCC)

679. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Debt/Loan > Loan Taken > Bank Loan > Dairy Loan

680. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Debt/Loan > Loan Taken > Bank Loan > Equipment Loan

681. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Debt/Loan > Loan Taken > Bank Loan > Working Capital Loan

682. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Debt/Loan > Loan Taken > Cooperative Society Loan

683. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Debt/Loan > Loan Taken > Private / Individual Loan

684. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Debt/Loan > Loan Taken > Microfinance Loan

685. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Debt/Loan > Loan Taken > Government Scheme Loan

686. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Debt/Loan > Loan Repayment > Principal Payment

687. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Debt/Loan > Loan Repayment > Interest Payment

688. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Debt/Loan > Loan Repayment > EMI Payment

689. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Debt/Loan > Money Lent > Loan Given to Family

690. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Debt/Loan > Money Lent > Loan Given to Other Farmers

691. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Debt/Loan > Money Lent > Other Lending

692. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Debt/Loan > Money Received Back > Loan Recovery from Family

693. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Debt/Loan > Money Received Back > Loan Recovery from Farmers

694. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Debt/Loan > Money Received Back > Other Recovery

695. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Debt/Loan > Outstanding Payments > Milk Payment Pending

696. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Debt/Loan > Outstanding Payments > Animal Sale Payment Pending

697. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Debt/Loan > Outstanding Payments > Other Receivables

698. Financial Ledger & Expense/Income Taxonomy > Taxonomy Leaf Node > Debt/Loan > Outstanding Payments > Advance Given

699. Zero-Cost AI Engine & Gemini DSS Integration > Navigation Component > AI Assistant Bottom Navigation Tab UI Button

700. Zero-Cost AI Engine & Gemini DSS Integration > Chat UI Component > AI Assistant Conversational Chat Interface Screen View

701. Zero-Cost AI Engine & Gemini DSS Integration > Context Aggregator > Context Payload Builder - BreedingHistoryPayloadBuilder

702. Zero-Cost AI Engine & Gemini DSS Integration > Context Aggregator > Context Payload Builder - HealthSummaryPayloadBuilder

703. Zero-Cost AI Engine & Gemini DSS Integration > Context Aggregator > Context Payload Builder - FinancialSummaryPayloadBuilder

704. Zero-Cost AI Engine & Gemini DSS Integration > Prompt Engine > System Prompt Template Container - Breeding Advice Context

705. Zero-Cost AI Engine & Gemini DSS Integration > Prompt Engine > System Prompt Template Container - Disease Symptoms Context

706. Zero-Cost AI Engine & Gemini DSS Integration > Prompt Engine > System Prompt Template Container - Financial Performance Context

707. Zero-Cost AI Engine & Gemini DSS Integration > UI Component > Gemini Decision Support System (DSS) Recommendation Card Panel

708. Zero-Cost AI Engine & Gemini DSS Integration > UI Banner Component > Non-Binding Veterinary / Management Advisory Disclaimer Banner

709. Zero-Cost AI Engine & Gemini DSS Integration > UI Display Component > Conversational Breeding Advisory Output Card Display

710. Non-Financial Operational Reports > Report Layout > Breeding Calendar / Timeline Overview Report Screen

711. Non-Financial Operational Reports > Card Widget > Breeding Calendar - Overdue Critical Action Cards (Red Priority)

712. Non-Financial Operational Reports > Card Widget > Breeding Calendar - Due Today Action Cards (Orange Priority)

713. Non-Financial Operational Reports > Card Widget > Breeding Calendar - Upcoming Today Action Cards (Yellow Priority)

714. Non-Financial Operational Reports > Summary Widget > Breeding Calendar - Next 30 Days Operations Summary Cards

715. Non-Financial Operational Reports > Report Layout > Vaccination & Deworming Compliance Report Screen

716. Non-Financial Operational Reports > Visual Gauge Component > Compliance Report - Overall Compliance Score Radial Gauge

717. Non-Financial Operational Reports > Panel Component > Compliance Report - Calf Deworming 7-Dose Tracker Panel

718. Non-Financial Operational Reports > Control Button Bar > Compliance Report - Batch Record Action Trigger Buttons

719. Non-Financial Operational Reports > Report Layout > Barren & Problem Animals Management Report Screen

720. Non-Financial Operational Reports > Card Panel > Barren Report - Critical Immediate Decision Cards (3+ Failed AIs / Barren)

721. Non-Financial Operational Reports > Calculation Card > Barren Report - Financial Loss Impact Calculator Card

722. Non-Financial Operational Reports > Card Panel > Barren Report - Watch List Early Warning Cards (1-2 Failed AIs / Long Open)

723. Non-Financial Operational Reports > Panel Component > Barren Report - Problem Resolution Success Stories Panel

724. Non-Financial Operational Reports > Report Layout > Herd Structure & Composition Analysis Report Screen

725. Non-Financial Operational Reports > Chart Wrapper > Herd Structure - Age Pyramid Horizontal Bar Chart Component

726. Non-Financial Operational Reports > Chart Wrapper > Herd Structure - Lactation Distribution Histogram Chart

727. Non-Financial Operational Reports > Summary Card > Herd Structure - Replacement Planning Pipeline Summary Card

728. Non-Financial Operational Reports > Report Layout > Disease & Treatment History Analysis Report Screen

729. Non-Financial Operational Reports > Chart Wrapper > Disease Report - Top 10 Common Conditions Bar Chart Component

730. Non-Financial Operational Reports > Chart Wrapper > Disease Report - Seasonal Pattern Disease Frequency Line Graph

731. Non-Financial Operational Reports > Panel Component > Disease Report - High-Risk Repeat Illness Animals Panel

732. Non-Financial Operational Reports > Summary Card > Disease Report - Preventive vs Treatment Cost Comparison Card

733. Voice Interface & Multimodal Input > Search UI Component > Global Search Overlay Gujarati Voice Search Trigger Button

734. Voice Interface & Multimodal Input > Audio Processor > Speech-to-Text Gujarati Voice Recognition Parser Engine

735. Voice Interface & Multimodal Input > Audio Processor > Speech-to-Text Hindi Voice Recognition Parser Engine

736. Voice Interface & Multimodal Input > Hardware Trigger > Camera Device Photo Capture Interface Trigger Button

737. Voice Interface & Multimodal Input > Media Control > Receipt / Bill Document Image Upload Control Button

738. Voice Interface & Multimodal Input > Media Control > Local Device Photo Gallery Selection Selector

739. Voice Interface & Multimodal Input > Camera Scanner Component > Camera Viewport Overlay Container

740. Voice Interface & Multimodal Input > Camera Scanner Component > Bounding Box Alignment Guide Frame Component

741. Voice Interface & Multimodal Input > Camera Scanner Component > Integrated Barcode & QR Code Scanner Decoder Module

742. Search Engine & Phonetic Transliteration > Search UI Component > Full-Screen Global Search Overlay Container Screen

743. Search Engine & Phonetic Transliteration > Filter Control Component > Search Filter Criteria - Animal Name Input

744. Search Engine & Phonetic Transliteration > Filter Control Component > Search Filter Criteria - Ear Tag Number Input

745. Search Engine & Phonetic Transliteration > Filter Control Component > Search Filter Criteria - Breed Autocomplete Dropdown

746. Search Engine & Phonetic Transliteration > Filter Control Component > Search Filter Criteria - Production Stage Multi-Select

747. Search Engine & Phonetic Transliteration > Filter Control Component > Search Filter Criteria - Age Category Dropdown

748. Search Engine & Phonetic Transliteration > Filter Control Component > Search Filter Criteria - Active Status Selector

749. Search Engine & Phonetic Transliteration > Query Engine > Local IndexedDB Real-Time Debounced Query Engine

750. Search Engine & Phonetic Transliteration > Transliteration Parser > Gujarati Phonetic Transliteration Parameter Parser

751. Search Engine & Phonetic Transliteration > Transliteration Parser > Hindi Phonetic Transliteration Parameter Parser

752. Search Engine & Phonetic Transliteration > Transliteration Parser > English Transliteration Parameter Parser

753. Offline Sync & Multi-Device Conflict Engine > IndexedDB Store > Dexie Local Store Handle - db.farmers

754. Offline Sync & Multi-Device Conflict Engine > IndexedDB Store > Dexie Local Store Handle - db.animals

755. Offline Sync & Multi-Device Conflict Engine > IndexedDB Store > Dexie Local Store Handle - db.production\_status

756. Offline Sync & Multi-Device Conflict Engine > IndexedDB Store > Dexie Local Store Handle - db.heat\_records

757. Offline Sync & Multi-Device Conflict Engine > IndexedDB Store > Dexie Local Store Handle - db.inseminations

758. Offline Sync & Multi-Device Conflict Engine > IndexedDB Store > Dexie Local Store Handle - db.calving\_records

759. Offline Sync & Multi-Device Conflict Engine > IndexedDB Store > Dexie Local Store Handle - db.calf\_details

760. Offline Sync & Multi-Device Conflict Engine > IndexedDB Store > Dexie Local Store Handle - db.vaccinations

761. Offline Sync & Multi-Device Conflict Engine > IndexedDB Store > Dexie Local Store Handle - db.dewormings

762. Offline Sync & Multi-Device Conflict Engine > IndexedDB Store > Dexie Local Store Handle - db.dehornings

763. Offline Sync & Multi-Device Conflict Engine > IndexedDB Store > Dexie Local Store Handle - db.health\_records

764. Offline Sync & Multi-Device Conflict Engine > IndexedDB Store > Dexie Local Store Handle - db.milk\_records

765. Offline Sync & Multi-Device Conflict Engine > IndexedDB Store > Dexie Local Store Handle - db.financial\_transactions

766. Offline Sync & Multi-Device Conflict Engine > IndexedDB Store > Dexie Local Store Handle - db.alerts

767. Offline Sync & Multi-Device Conflict Engine > IndexedDB Store > Dexie Local Store Handle - db.activity\_log

768. Offline Sync & Multi-Device Conflict Engine > IndexedDB Store > Dexie Local Store Handle - db.syncQueue

769. Offline Sync & Multi-Device Conflict Engine > Sync Operation Flag > Sync Queue Pending Operation Item (crdt\_op\_queue)

770. Offline Sync & Multi-Device Conflict Engine > Sync Engine Component > Workbox Background Sync Queue Processor

771. Offline Sync & Multi-Device Conflict Engine > Sync Engine Component > Exponential Backoff Retry Strategy Handler

772. Offline Sync & Multi-Device Conflict Engine > Sync Engine Component > Last-Write-Wins (LWW) Server Timestamp Conflict Resolver Engine

773. Offline Sync & Multi-Device Conflict Engine > Status Badge Component > Visual Sync Indicator - Synced Badge State (Green)

774. Offline Sync & Multi-Device Conflict Engine > Status Badge Component > Visual Sync Indicator - Pending Queue Badge State (Yellow)

775. Offline Sync & Multi-Device Conflict Engine > Status Badge Component > Visual Sync Indicator - Sync Error Badge State (Red)

776. Settings & Preferences Subsystem > Settings Screen Container > Farm Profile Configuration Screen View

777. Settings & Preferences Subsystem > Settings Screen Container > Alert Preferences Configuration Screen View

778. Settings & Preferences Subsystem > Settings Screen Container > Default Values Configuration Screen View

779. Settings & Preferences Subsystem > Settings Screen Container > Language & Display Configuration Screen View

780. Settings & Preferences Subsystem > Settings Screen Container > Backup & Restore Configuration Screen View

781. Settings & Preferences Subsystem > Settings Screen Container > Quick Actions Customization Screen View

782. Settings & Preferences Subsystem > Settings Screen Container > Notifications Configuration Screen View

783. Settings & Preferences Subsystem > Settings Screen Container > Data Management Configuration Screen View

784. Settings & Preferences Subsystem > Settings Screen Container > Sync & Storage Configuration Screen View

785. Settings & Preferences Subsystem > Settings Screen Container > Advanced Settings Configuration Screen View

786. Settings & Preferences Subsystem > Settings Screen Container > Help & Support Screen View

787. Settings & Preferences Subsystem > Settings Screen Container > About App Screen View

788. Settings & Preferences Subsystem > Form Field > Farm Profile - Owner Name Input 789. Settings & Preferences Subsystem > Form Field > Farm Profile - Farm Name Input

790. Settings & Preferences Subsystem > Form Field > Farm Profile - Phone Number Input 791. Settings & Preferences Subsystem > Dropdown Field > Farm Profile - State Dropdown 792. Settings & Preferences Subsystem > Dropdown Field > Farm Profile - District Dropdown 793. Settings & Preferences Subsystem > Form Field > Farm Profile - Village / Town Input 794. Settings & Preferences Subsystem > Media Upload > Farm Profile - Farm Logo / Photo

Upload Button 795. Settings & Preferences Subsystem > Form Field > Farm Profile - Cooperative Name

Selector 796. Settings & Preferences Subsystem > Form Field > Farm Profile - Cooperative Member

ID Input 797. Settings & Preferences Subsystem > Form Field > Farm Profile - Regular Vet Name &

Contact Input 798. Settings & Preferences Subsystem > Form Field > Farm Profile - AI Technician Name &

Contact Input 799. Settings & Preferences Subsystem > Range Slider / Input > Alert Preferences -

Vaccination Advance Notice Days Input (1-30 Days, Default: 7) 800. Settings & Preferences Subsystem > Range Slider / Input > Alert Preferences -

Deworming Advance Notice Days Input (5-30 Days, Default: 5) 801. Settings & Preferences Subsystem > Range Slider / Input > Alert Preferences - Heat

Expected Advance Notice Days Input (1-3 Days, Default: 2) 802. Settings & Preferences Subsystem > Range Slider / Input > Alert Preferences - Calving

Expected Advance Notice Days Input (3-10 Days, Default: 5) 803. Settings & Preferences Subsystem > Range Slider / Input > Alert Preferences - PD Test

Initial Days Input (60-90 Days, Default: 75) 804. Settings & Preferences Subsystem > Dropdown Control > Alert Preferences - PD Test

Repeat Frequency Selector (Daily / Every 3 Days / Weekly) 805. Settings & Preferences Subsystem > Range Slider / Input > Alert Preferences -

Dehorning Trigger Age Days Input (14-56 Days, Default: 28) 806. Settings & Preferences Subsystem > Range Slider / Input > Alert Preferences -

Dehorning Stop Age Days Input (90-180 Days, Default: 150) 807. Settings & Preferences Subsystem > Toggle Control > Default Values - Auto-Calculate

Deworming Dosage Toggle 808. Settings & Preferences Subsystem > Dropdown Control > Default Values - Default

Deworming Route Selector 809. Settings & Preferences Subsystem > Form Field > Default Values - Default Adult

Deworming Interval Days Input (Default: 90) 810. Settings & Preferences Subsystem > Form Field > Default Values - Default Vaccine

Repeat Interval Inputs 811. Settings & Preferences Subsystem > Selection Control > Language & Display - Primary

Language Selector (Gujarati / Hindi / English) 812. Settings & Preferences Subsystem > Dropdown Control > Language & Display - Theme

Mode Selector (Auto System / Light / Dark) 813. Settings & Preferences Subsystem > Layer Strategy Item > Backup Layer 1 - Real-Time

Automatic Firebase Sync Module

814. Settings & Preferences Subsystem > Layer Strategy Item > Backup Layer 2 - Manual JSON Export Download Trigger Button

815. Settings & Preferences Subsystem > Layer Strategy Item > Backup Layer 3 - Scheduled Automatic Local JSON Backup Module

816. Settings & Preferences Subsystem > Toggle Control > Layer 3 Backup - Automatic Local Backup Enable Toggle

817. Settings & Preferences Subsystem > Dropdown Control > Layer 3 Backup - Schedule Frequency Selector (Daily / Every 3 Days / Weekly / Bi-Weekly / Monthly)

818. Settings & Preferences Subsystem > Time Picker > Layer 3 Backup - Scheduled Execution Time Picker (Default: 2:00 AM)

819. Settings & Preferences Subsystem > Range Slider > Layer 3 Backup - Retention Policy File Count Slider (1-10 Files, Default: 10)

820. Settings & Preferences Subsystem > Layer Strategy Item > Backup Layer 4 - Google Drive Cloud Backup Module

821. Settings & Preferences Subsystem > Action Button > Layer 4 Backup - Connect Google Account Button

822. Settings & Preferences Subsystem > Action Button > Layer 4 Backup - Manual Cloud Backup Now Trigger

823. Settings & Preferences Subsystem > Action Button > Restore Module - Restore from Local JSON File Picker Button

824. Settings & Preferences Subsystem > Action Button > Restore Module - Restore from Google Drive Cloud Selector Button

825. Settings & Preferences Subsystem > Drag Control > Quick Actions Customization - Drag & Drop Reorder Action Handle

826. Settings & Preferences Subsystem > Toggle Control > Quick Actions Customization - Action Show / Hide Toggle

827. Settings & Preferences Subsystem > Toggle Control > Notifications - In-App Notification Badge Enable Toggle

828. Settings & Preferences Subsystem > Toggle Control > Notifications - Push Notification Lock Screen Toggle

829. Settings & Preferences Subsystem > Time Picker > Notifications - Daily Summary Notification Time Picker

830. Settings & Preferences Subsystem > Dropdown Control > Notifications - Custom Alert Sound Priority Selector

831. Settings & Preferences Subsystem > Form Field > Data Management - Auto-Archive Threshold Slider (Years)

832. Settings & Preferences Subsystem > Range Slider > Data Management - App Storage Threshold Warning Slider (100MB - 2GB, Default: 500MB)

833. Settings & Preferences Subsystem > Form Field > Data Management - Max Photos Per Animal Input (Default: 5)

834. Settings & Preferences Subsystem > Form Field > Data Management - Max Receipts Per Transaction Input (1-3, Default: 1)

835. Settings & Preferences Subsystem > Dropdown Control > Sync & Storage - Sync Mode Selector (Auto Always / WiFi Only / Manual / Scheduled)

836. Settings & Preferences Subsystem > Action Button > Advanced Settings - Clear Temporary Cache Button

837. Settings & Preferences Subsystem > Action Button > Advanced Settings - Reset Preferences to Default Button

838. Settings & Preferences Subsystem > Safeguard Dialog > Data Management - Factory Reset Confirmation Dialog Container (DELETE Type-In Protection)

839. Settings & Preferences Subsystem > Safeguard Dialog > Data Management - Account Deletion Confirmation Modal Container