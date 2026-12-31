# Changelog

## [2.9.0](https://github.com/theEvilReaper/DartPoet/compare/2.8.0...2.9.0) (2026-12-31)


### Features

* **class:** deprecate enumClass in favor of EnumSpec ([#383](https://github.com/theEvilReaper/DartPoet/issues/383)) ([5b730bd](https://github.com/theEvilReaper/DartPoet/commit/5b730bd9dbb97f776eee52d3438168c0379626b5))
* **class:** support primary constructors ([#384](https://github.com/theEvilReaper/DartPoet/issues/384)) ([a4ae9dd](https://github.com/theEvilReaper/DartPoet/commit/a4ae9dd197ca4fdb673fafe357b2758bcb3f0fd8))
* **constructor:** support annotations on constructors ([#380](https://github.com/theEvilReaper/DartPoet/issues/380)) ([dcf672b](https://github.com/theEvilReaper/DartPoet/commit/dcf672b4c92e8bc726cb2749eedfe510fd0f869f))
* **constructor:** support constructors with a body ([#378](https://github.com/theEvilReaper/DartPoet/issues/378)) ([04421ff](https://github.com/theEvilReaper/DartPoet/commit/04421ffbd386621e45fe5da2250e2018b7bb9457))
* **enum:** support primary constructors ([#386](https://github.com/theEvilReaper/DartPoet/issues/386)) ([6d2ec13](https://github.com/theEvilReaper/DartPoet/commit/6d2ec1383ccdea1f16ec65c82a62d6d4c16b281d))
* **file:** add a header for generated files ([#405](https://github.com/theEvilReaper/DartPoet/issues/405)) ([0cecf7e](https://github.com/theEvilReaper/DartPoet/commit/0cecf7e261ba9deeeafdd31ec11452cf7af438e6))
* **file:** support older dart versions ([#392](https://github.com/theEvilReaper/DartPoet/issues/392)) ([9fabc5b](https://github.com/theEvilReaper/DartPoet/commit/9fabc5b77bca4f3425616984db03acf76d4914a0))
* **property:** add support for abstract fields ([#396](https://github.com/theEvilReaper/DartPoet/issues/396)) ([55eb79b](https://github.com/theEvilReaper/DartPoet/commit/55eb79b9a4f9bd2883fff40429e6ed19d2520a6a))


### Bug Fixes

* **annotation:** separate multiple annotations ([#381](https://github.com/theEvilReaper/DartPoet/issues/381)) ([0f7105c](https://github.com/theEvilReaper/DartPoet/commit/0f7105c92c86ad0254fceaf37dc75dbf7a8293b5))
* **code:** write numbers the same on every system ([#403](https://github.com/theEvilReaper/DartPoet/issues/403)) ([d944853](https://github.com/theEvilReaper/DartPoet/commit/d944853fe69d266b8e1b2a9c4cb2edcc5704a8b9))
* **function:** remove the abstract keyword from methods ([#391](https://github.com/theEvilReaper/DartPoet/issues/391)) ([4118bce](https://github.com/theEvilReaper/DartPoet/commit/4118bceb8f9f116f5aea53991929f5e5bf5be839))
* **modifier:** reject modifiers which have no effect ([#406](https://github.com/theEvilReaper/DartPoet/issues/406)) ([3fc8d08](https://github.com/theEvilReaper/DartPoet/commit/3fc8d08849470baa84aed36a80ba5d04a54a35b0))
* **modifier:** remove modifiers which do not exist in dart ([#407](https://github.com/theEvilReaper/DartPoet/issues/407)) ([2bf4414](https://github.com/theEvilReaper/DartPoet/commit/2bf4414eed176395a7b0e091dfb8d6333e8ed7e6))
* **modifier:** write modifiers in the order dart expects ([#401](https://github.com/theEvilReaper/DartPoet/issues/401)) ([c2808e7](https://github.com/theEvilReaper/DartPoet/commit/c2808e7bffeb0b6fed53e87b5b003b823c3da58d))
* **parameter:** keep named parameters without a default value named ([#387](https://github.com/theEvilReaper/DartPoet/issues/387)) ([23a9376](https://github.com/theEvilReaper/DartPoet/commit/23a93765ce3ce8c74bf8ecfeb1ef281677f8ab8b))
* **parameter:** write nullable and optional parameters correctly ([#402](https://github.com/theEvilReaper/DartPoet/issues/402)) ([2463c0c](https://github.com/theEvilReaper/DartPoet/commit/2463c0cd211942f62abc5b1a36d8c02f96bd2e6b))

## [2.8.0](https://github.com/theEvilReaper/DartPoet/compare/2.7.0...2.8.0) (2026-10-30)


### Features

* **types:** add doc() to class, enum, mixin and extension type builders ([#354](https://github.com/theEvilReaper/DartPoet/issues/354)) ([1e03a44](https://github.com/theEvilReaper/DartPoet/commit/1e03a44d4484d3883d72ec97b0056c9a8e94d63c))


### Bug Fixes

* **constructor:** stop builder changes after build() from affecting the constructor ([#362](https://github.com/theEvilReaper/DartPoet/issues/362)) ([7662ba9](https://github.com/theEvilReaper/DartPoet/commit/7662ba9fdaefdf2057263b75e8a44e562e7eea37))
* **directive:** validate import aliases and library names as identifiers ([#368](https://github.com/theEvilReaper/DartPoet/issues/368)) ([84eddab](https://github.com/theEvilReaper/DartPoet/commit/84eddab560a751c9ce7a76ecf10db0815391f0ba))
* **extension-type:** emit annotations above the declaration ([#355](https://github.com/theEvilReaper/DartPoet/issues/355)) ([4e7c03a](https://github.com/theEvilReaper/DartPoet/commit/4e7c03ab33a730b4f315c955e96bdfbd48b13353))
* **function:** add underscore prefix to private getters and setters ([#361](https://github.com/theEvilReaper/DartPoet/issues/361)) ([625839a](https://github.com/theEvilReaper/DartPoet/commit/625839a53b7471845c84efb561037949ff9b8add))
* **function:** copy given type when invoking toBuilder ([#357](https://github.com/theEvilReaper/DartPoet/issues/357)) ([7e1ac1f](https://github.com/theEvilReaper/DartPoet/commit/7e1ac1fcd86da4380dc6d9722bc5a2e8a7dc1ce1))
* **function:** deprecate lambda() and make it generate arrow functions ([#365](https://github.com/theEvilReaper/DartPoet/issues/365)) ([fb298c7](https://github.com/theEvilReaper/DartPoet/commit/fb298c78476910975c45417b595b46417223ff25))
* **function:** keep body arguments when converting a FunctionSpec to a builder ([#359](https://github.com/theEvilReaper/DartPoet/issues/359)) ([b506db1](https://github.com/theEvilReaper/DartPoet/commit/b506db1248dd146e583ffe4eb42f05924ed8fe58))
* **function:** stop build() from mutating the private modifier ([#358](https://github.com/theEvilReaper/DartPoet/issues/358)) ([81da3fe](https://github.com/theEvilReaper/DartPoet/commit/81da3fed1b2df911911d49270f8a27c94ef3f01c))
* **property:** allow private modifier on untyped const properties ([#367](https://github.com/theEvilReaper/DartPoet/issues/367)) ([bf92533](https://github.com/theEvilReaper/DartPoet/commit/bf92533edff9958bf634240bc39fc7d7d2ab1af4))
* **property:** keep private modifier when converting a property to a builder ([#360](https://github.com/theEvilReaper/DartPoet/issues/360)) ([2fec9b4](https://github.com/theEvilReaper/DartPoet/commit/2fec9b41e085293568ba1d7310216f3d6607a6d7))
* **property:** stop later changes from affecting an already built constant ([#363](https://github.com/theEvilReaper/DartPoet/issues/363)) ([c3244da](https://github.com/theEvilReaper/DartPoet/commit/c3244da502728498207d0afbe7832fb71e9ee967))
* **property:** stop later changes from affecting an already built property ([#364](https://github.com/theEvilReaper/DartPoet/issues/364)) ([4bddc02](https://github.com/theEvilReaper/DartPoet/commit/4bddc0262c285b29b81a6e89c707f007749dbebd))
* **spec:** stop later doc changes from affecting already built functions and properties ([#366](https://github.com/theEvilReaper/DartPoet/issues/366)) ([75a7d9b](https://github.com/theEvilReaper/DartPoet/commit/75a7d9b6280330d2131db80c91e14deb07506dde))

## [2.7.0](https://github.com/theEvilReaper/DartPoet/compare/2.6.0...2.7.0) (2026-10-21)


### Features

* **function:** support sync* and async* generator functions ([#338](https://github.com/theEvilReaper/DartPoet/issues/338)) ([5f071c4](https://github.com/theEvilReaper/DartPoet/commit/5f071c44b04c2213b7622705b49c0d8fd5a7e354))
* **lib:** allow unnamed library definitions ([#351](https://github.com/theEvilReaper/DartPoet/issues/351)) ([6cbbe00](https://github.com/theEvilReaper/DartPoet/commit/6cbbe0069c7d2418dfa6b2b4aff6aacf7b066eaf))


### Bug Fixes

* **constructor:** add space before the initializer list colon ([#343](https://github.com/theEvilReaper/DartPoet/issues/343)) ([f66c54d](https://github.com/theEvilReaper/DartPoet/commit/f66c54d654b1040e08334b3dbbb04158cf3dd365))
* **constructor:** reject arrow syntax on generative constructors ([#341](https://github.com/theEvilReaper/DartPoet/issues/341)) ([5c6958a](https://github.com/theEvilReaper/DartPoet/commit/5c6958a2fa095448900185de2d2591c367de0ee8))
* **directive:** polish unnamed library error messages and KDoc ([a46cb95](https://github.com/theEvilReaper/DartPoet/commit/a46cb954d01e93411a11a102fb19b6114a364270))
* **file:** copy docs and extensions into immutable lists ([#346](https://github.com/theEvilReaper/DartPoet/issues/346)) ([d95a3b8](https://github.com/theEvilReaper/DartPoet/commit/d95a3b8329ef015d1ce9c85e0788504bbb458b4f))
* **file:** copy typeDefs in DartFile.toBuilder() ([7f7cc30](https://github.com/theEvilReaper/DartPoet/commit/7f7cc30c997f55bf54e1606145765b4ace311754))
* **file:** correct error messages for file name and indent validation ([#349](https://github.com/theEvilReaper/DartPoet/issues/349)) ([a856cf3](https://github.com/theEvilReaper/DartPoet/commit/a856cf3e2e924f09f642cd4c55f504f69b26b953))
* **file:** emit file annotations before the library directive ([#345](https://github.com/theEvilReaper/DartPoet/issues/345)) ([c5f7f6d](https://github.com/theEvilReaper/DartPoet/commit/c5f7f6dba500a4015cc1c68480d2874bc4fecf27))

## [2.6.0](https://github.com/theEvilReaper/DartPoet/compare/2.5.1...2.6.0) (2026-10-02)


### Features

* **code:** support patterns in if-case, declarations, assignments and for-in loops ([#333](https://github.com/theEvilReaper/DartPoet/issues/333)) ([0b8cc09](https://github.com/theEvilReaper/DartPoet/commit/0b8cc0982e24a1ce2ae33404e7bc0c2542f6631c))
* **pattern:** add more pattern implementations ([#328](https://github.com/theEvilReaper/DartPoet/issues/328)) ([802c4f5](https://github.com/theEvilReaper/DartPoet/commit/802c4f5a312e69a6aeb6a9f84bae1640213ddf1f))


### Bug Fixes

* **code:** use blank lines like dart format ([#334](https://github.com/theEvilReaper/DartPoet/issues/334)) ([2e75476](https://github.com/theEvilReaper/DartPoet/commit/2e75476393c18a054ffd1a82938499a52801e5ec))

## [2.5.1](https://github.com/theEvilReaper/DartPoet/compare/2.5.0...2.5.1) (2026-09-29)


### Bug Fixes

* **code:** allow keywords like get, set and on as names ([#327](https://github.com/theEvilReaper/DartPoet/issues/327)) ([9c0b789](https://github.com/theEvilReaper/DartPoet/commit/9c0b789da6012903d04748f08ddd86cc762a14b8))
* **code:** generate correct number and string literals ([#326](https://github.com/theEvilReaper/DartPoet/issues/326)) ([18ab87a](https://github.com/theEvilReaper/DartPoet/commit/18ab87ac947eee0f7a027f6864fcca6e1cde8617))

## [2.5.0](https://github.com/theEvilReaper/DartPoet/compare/2.4.0...2.5.0) (2026-09-19)


### Features

* **code:** add extension type support ([#323](https://github.com/theEvilReaper/DartPoet/issues/323)) ([454f8b6](https://github.com/theEvilReaper/DartPoet/commit/454f8b6ead7c439e9c1c67e489f437770f093499))
* **code:** add pattern case handling ([#324](https://github.com/theEvilReaper/DartPoet/issues/324)) ([cc8ad22](https://github.com/theEvilReaper/DartPoet/commit/cc8ad22c53ac33d6e973f7dde2e3c11ead3399ca))
* **code:** add switch case support ([#320](https://github.com/theEvilReaper/DartPoet/issues/320)) ([80ae59e](https://github.com/theEvilReaper/DartPoet/commit/80ae59e32bad9e87830d0ac30cc2afcb2a16e937))


### Bug Fixes

* **test:** avoid deprecated method usage ([35fde49](https://github.com/theEvilReaper/DartPoet/commit/35fde4977e618c4e2c0da24b395b4f999b08abb1))

## [2.4.0](https://github.com/theEvilReaper/DartPoet/compare/2.3.2...2.4.0) (2026-09-05)


### Features

* **class:** support mixin modifiers ([#309](https://github.com/theEvilReaper/DartPoet/issues/309)) ([88a540c](https://github.com/theEvilReaper/DartPoet/commit/88a540ce5e1d72338baa9453fcff2820cb5899de))
* **extension:** support GenericMethods interface ([#316](https://github.com/theEvilReaper/DartPoet/issues/316)) ([52f3f90](https://github.com/theEvilReaper/DartPoet/commit/52f3f9007cb15b6ce58eede334fc0b38a27f185d))
* **function:** support GenericMethods interface ([#315](https://github.com/theEvilReaper/DartPoet/issues/315)) ([251be63](https://github.com/theEvilReaper/DartPoet/commit/251be6373323346919f642230a59aaad5133f077))
* **meta:** add GenericMethods interface ([#314](https://github.com/theEvilReaper/DartPoet/issues/314)) ([7aa5d24](https://github.com/theEvilReaper/DartPoet/commit/7aa5d24e3b48e6fe2297ccd1730906364283f85f))

## [2.3.2](https://github.com/theEvilReaper/DartPoet/compare/2.3.1...2.3.2) (2026-09-02)


### Bug Fixes

* **directive:** append .dart extension to relative imports ([#304](https://github.com/theEvilReaper/DartPoet/issues/304)) ([f81df41](https://github.com/theEvilReaper/DartPoet/commit/f81df41feb92ab7f02522dc1b6f158c29af0d6f4))
* **directive:** improve consistency across directive implementations ([#306](https://github.com/theEvilReaper/DartPoet/issues/306)) ([ff0edcc](https://github.com/theEvilReaper/DartPoet/commit/ff0edcc7b929ac8497f02f481bf5986e76647033))
* **file:** improve relative import path validation ([#308](https://github.com/theEvilReaper/DartPoet/issues/308)) ([4267d79](https://github.com/theEvilReaper/DartPoet/commit/4267d796e0403a256371c939a595b3381ae4ebfd))

## [2.3.1](https://github.com/theEvilReaper/DartPoet/compare/2.3.0...2.3.1) (2026-08-24)


### Bug Fixes

* **file:** allow generated files to reference other folders in the same project ([#300](https://github.com/theEvilReaper/DartPoet/issues/300)) ([9bb00a9](https://github.com/theEvilReaper/DartPoet/commit/9bb00a9c7568ce1f476f4f26116c0f4ab5c9aca6))

## [2.3.0](https://github.com/theEvilReaper/DartPoet/compare/2.2.0...2.3.0) (2026-08-20)


### Features

* **type:** add support for record types ([#297](https://github.com/theEvilReaper/DartPoet/issues/297)) ([1f5b008](https://github.com/theEvilReaper/DartPoet/commit/1f5b0081292a4308093bc78aa884a775b373a24b))

## [2.2.0](https://github.com/theEvilReaper/DartPoet/compare/2.1.0...2.2.0) (2026-08-16)


### Features

* add external modifier support ([#292](https://github.com/theEvilReaper/DartPoet/issues/292)) ([4841e1f](https://github.com/theEvilReaper/DartPoet/commit/4841e1fc30d3fd5ff53ce16b02747b0aae36ff4c))
* **class:** add support for the mixin 'on' clause ([#295](https://github.com/theEvilReaper/DartPoet/issues/295)) ([29fbc69](https://github.com/theEvilReaper/DartPoet/commit/29fbc69ffb620602202a3d719bce78933072bf4e))
* **file:** add support for top level functions and properties ([#296](https://github.com/theEvilReaper/DartPoet/issues/296)) ([12a84a8](https://github.com/theEvilReaper/DartPoet/commit/12a84a81d663335f475376e82534a16c883abacb))

## [2.1.0](https://github.com/theEvilReaper/DartPoet/compare/2.0.3...2.1.0) (2026-08-15)


### ⚠ BREAKING CHANGES

* **class:** remove library as a valid class type ([#291](https://github.com/theEvilReaper/DartPoet/issues/291))

### Features

* add operator overloading support ([#285](https://github.com/theEvilReaper/DartPoet/issues/285)) ([06b3641](https://github.com/theEvilReaper/DartPoet/commit/06b36412c55183264a8620cca7a3fa1c8c8c5446))
* **parameter:** support super.fieldName parameters ([#279](https://github.com/theEvilReaper/DartPoet/issues/279)) ([c0e05c1](https://github.com/theEvilReaper/DartPoet/commit/c0e05c18f626daec05bd3314ff2750dd26e21d8e))
* **type:** add FunctionTypeName for inline Dart function types ([#281](https://github.com/theEvilReaper/DartPoet/issues/281)) ([6e81b7a](https://github.com/theEvilReaper/DartPoet/commit/6e81b7abe494c7d40097df2c54d949fdc8f0b50b))
* **typedef:** add support for documentation comments and annotations ([#289](https://github.com/theEvilReaper/DartPoet/issues/289)) ([4ad2c15](https://github.com/theEvilReaper/DartPoet/commit/4ad2c1599490261f3505715c57b97bfb14981b10))
* **type:** support bounded generic type parameters ([#284](https://github.com/theEvilReaper/DartPoet/issues/284)) ([1a492bd](https://github.com/theEvilReaper/DartPoet/commit/1a492bde0a3ca5579189171e695021df9d04582f))


### Bug Fixes

* correct typedef and parameter-checker validation bugs ([#288](https://github.com/theEvilReaper/DartPoet/issues/288)) ([70ab280](https://github.com/theEvilReaper/DartPoet/commit/70ab280c3307087b8caaf5105bbbc8e921cfcab5))
* **function:** emit round brackets when no parameters are present ([#282](https://github.com/theEvilReaper/DartPoet/issues/282)) ([c7ce916](https://github.com/theEvilReaper/DartPoet/commit/c7ce9163a1b3ab181eaa8a46385418322b49769e))
* **parameter:** add missign coVariant copy and add test for that case ([e3d739f](https://github.com/theEvilReaper/DartPoet/commit/e3d739fa1781534615109e5ac0e5bead71e92b45))
* **type:** doubled nullable marker on generic type arguments ([#283](https://github.com/theEvilReaper/DartPoet/issues/283)) ([533baf1](https://github.com/theEvilReaper/DartPoet/commit/533baf18d9858c9b2fbd08c9253a11c8ae7f4454))


### Miscellaneous Chores

* **class:** remove library as a valid class type ([#291](https://github.com/theEvilReaper/DartPoet/issues/291)) ([b6fc1d5](https://github.com/theEvilReaper/DartPoet/commit/b6fc1d502c89a5ae113a7c2da96785e65d084ed5))

## [2.0.3](https://github.com/theEvilReaper/DartPoet/compare/2.0.2...2.0.3) (2026-08-07)


### Bug Fixes

* **class:** validate library classes before generation ([#274](https://github.com/theEvilReaper/DartPoet/issues/274)) ([18328fc](https://github.com/theEvilReaper/DartPoet/commit/18328fc150d5854cc2e6c67fb230687f2a5e483d))
* **deps:** update junit-framework monorepo to v6.1.3 ([#277](https://github.com/theEvilReaper/DartPoet/issues/277)) ([0d4f272](https://github.com/theEvilReaper/DartPoet/commit/0d4f2725b7e510639d8fa97c5c0a88c026fecf55))
* **typedef:** stop emitting default parameter values in typedefs ([#275](https://github.com/theEvilReaper/DartPoet/issues/275)) ([1efec65](https://github.com/theEvilReaper/DartPoet/commit/1efec655988e9ef2455d6e791e0a565d27a9e2bb))

## [2.0.2](https://github.com/theEvilReaper/DartPoet/compare/2.0.1...2.0.2) (2026-08-03)


### Bug Fixes

* **release:** Rename OneLiteFeather repository secrets ([382c6fe](https://github.com/theEvilReaper/DartPoet/commit/382c6fe93d54182271c9dc97dfd6850be34b9fdf))
* **release:** We love gradle ([7fe1bc7](https://github.com/theEvilReaper/DartPoet/commit/7fe1bc7eb164b756d7450ff9c9847c40229e246a))

## [2.0.1](https://github.com/theEvilReaper/DartPoet/compare/v2.0.0...2.0.1) (2026-08-03)


### Bug Fixes

* **release:** Bump version to 2.0.0 ([6ec36ed](https://github.com/theEvilReaper/DartPoet/commit/6ec36edc89654fde8e79aff65ebaea9528f9d22f))
* **release:** release please comment ([d8f37a7](https://github.com/theEvilReaper/DartPoet/commit/d8f37a760fb3d02ea2aab268bbcbbdf87823cac5))
* **release:** Remove from workflow some release please settings ([a480e7b](https://github.com/theEvilReaper/DartPoet/commit/a480e7bd5292123e6473ac2b547b2741e4cab7a5))
* **release:** Remove release type from packages ([238b41f](https://github.com/theEvilReaper/DartPoet/commit/238b41f19450f26c8bffafe5c894552ea4f0115f))

## [2.0.0](https://github.com/theEvilReaper/DartPoet/compare/v1.1.0...v2.0.0) (2026-08-03)


### ⚠ BREAKING CHANGES

* **inheritance:** allow deeper class inheritance ([#263](https://github.com/theEvilReaper/DartPoet/issues/263))

### Features

* **analyze:** add more test cases to the dart analyze part ([#267](https://github.com/theEvilReaper/DartPoet/issues/267)) ([e4e4ac7](https://github.com/theEvilReaper/DartPoet/commit/e4e4ac7357b329d3f7fe11ed498bb39656faaef4))
* **ci:** add Dart analyzer verification pipeline ([#262](https://github.com/theEvilReaper/DartPoet/issues/262)) ([ac048de](https://github.com/theEvilReaper/DartPoet/commit/ac048ded83190ff9255905b4daaf67a0191ca662))
* **ci:** switch to Release Please ([#257](https://github.com/theEvilReaper/DartPoet/issues/257)) ([35274e0](https://github.com/theEvilReaper/DartPoet/commit/35274e0f0991042ce29bbefe846fe7199ff8eba8))
* **class:** add support for sealed/base/interface modifiers ([#261](https://github.com/theEvilReaper/DartPoet/issues/261)) ([ac8dbd2](https://github.com/theEvilReaper/DartPoet/commit/ac8dbd22141de7985b909f7a8e018cb74a2e5fd1))


### Bug Fixes

* **class:** add JvmName annotation to avoid reserved keyword conflict ([b4a16cb](https://github.com/theEvilReaper/DartPoet/commit/b4a16cb0eb8606d1042c04b2672315b90787e9cf))
* **class:** add missing genericCast copy ([430170d](https://github.com/theEvilReaper/DartPoet/commit/430170d4fc9e2a07a4e055d0ef0662b5be1b878a))
* **class:** reject parameterized class generic declarations ([#268](https://github.com/theEvilReaper/DartPoet/issues/268)) ([18c2428](https://github.com/theEvilReaper/DartPoet/commit/18c242897260fb717fc4e563b5350a9367dea35f))


### Code Refactoring

* **inheritance:** allow deeper class inheritance ([#263](https://github.com/theEvilReaper/DartPoet/issues/263)) ([97853b2](https://github.com/theEvilReaper/DartPoet/commit/97853b28c4f96ed04c0b52929df1c4f0348eb0d0))

## [1.0.15](https://github.com/theEvilReaper/DartPoet/compare/v1.0.14...v1.0.15) (2026-07-27)


### Bug Fixes

* **code:** remove java doc syntax ([10f5c6b](https://github.com/theEvilReaper/DartPoet/commit/10f5c6b2dda7eaabe36a51bac2ddb0e7cd691ca4))

## [1.0.14](https://github.com/theEvilReaper/DartPoet/compare/v1.0.13...v1.0.14) (2026-07-20)


### Bug Fixes

* improve private modifier handling ([#254](https://github.com/theEvilReaper/DartPoet/issues/254)) ([27f6029](https://github.com/theEvilReaper/DartPoet/commit/27f6029829fe98be3ab045295b41749440b69dc1))

## [1.0.13](https://github.com/theEvilReaper/DartPoet/compare/v1.0.12...v1.0.13) (2026-07-14)


### Bug Fixes

* **deps:** update junit-framework monorepo to v6.1.2 ([#250](https://github.com/theEvilReaper/DartPoet/issues/250)) ([5b27716](https://github.com/theEvilReaper/DartPoet/commit/5b27716f6e8df4983843c522eb5b9ed27869781b))

## [1.0.12](https://github.com/theEvilReaper/DartPoet/compare/v1.0.11...v1.0.12) (2026-06-29)


### Bug Fixes

* **deps:** update junit-framework monorepo to v6.1.1 ([#246](https://github.com/theEvilReaper/DartPoet/issues/246)) ([eb32084](https://github.com/theEvilReaper/DartPoet/commit/eb32084422e28fddadc3e141f8c794ac57c08ca3))

## [1.0.11](https://github.com/theEvilReaper/DartPoet/compare/v1.0.10...v1.0.11) (2026-05-22)


### Bug Fixes

* **deps:** update junit-framework monorepo to v6.1.0 ([#239](https://github.com/theEvilReaper/DartPoet/issues/239)) ([8933739](https://github.com/theEvilReaper/DartPoet/commit/89337395dad7645e32c323bebb3c1bc22c3bf161))

## [1.0.10](https://github.com/theEvilReaper/DartPoet/compare/v1.0.9...v1.0.10) (2026-03-26)


### Bug Fixes

* string literal write ([#231](https://github.com/theEvilReaper/DartPoet/issues/231)) ([8ab647e](https://github.com/theEvilReaper/DartPoet/commit/8ab647e46fdf6879b647b54bc2495b2a42778d84))

## [1.0.9](https://github.com/theEvilReaper/DartPoet/compare/v1.0.8...v1.0.9) (2026-03-03)


### Bug Fixes

* **build:** use project version for Maven coordinates ([2484f59](https://github.com/theEvilReaper/DartPoet/commit/2484f593b93ec47ac5ff37765f08ac91dcb0da9e))

## [1.0.8](https://github.com/theEvilReaper/DartPoet/compare/v1.0.7...v1.0.8) (2026-03-03)


### Bug Fixes

* **build:** move group and version definitions to gradle.properties and adjust Maven publishing configuration ([8f67f70](https://github.com/theEvilReaper/DartPoet/commit/8f67f7095599b6a1b06e8fbbf8c3dfb19487833b))

## [1.0.7](https://github.com/theEvilReaper/DartPoet/compare/v1.0.6...v1.0.7) (2026-03-03)


### Bug Fixes

* **ci:** Retrigger build ([af466e6](https://github.com/theEvilReaper/DartPoet/commit/af466e64c7ce6fc0fdd446a626a724a1b03da28e))

## [1.0.6](https://github.com/theEvilReaper/DartPoet/compare/v1.0.5...v1.0.6) (2026-03-03)


### Bug Fixes

* **build:** update Gradle publish command in release configuration ([0eca4e9](https://github.com/theEvilReaper/DartPoet/commit/0eca4e9ef8ae491097913639c0e407f824760a6f))

## [1.0.5](https://github.com/theEvilReaper/DartPoet/compare/v1.0.4...v1.0.5) (2026-03-03)


### Bug Fixes

* **build:** add custom Maven publishing configuration ([4b608e3](https://github.com/theEvilReaper/DartPoet/commit/4b608e38d087557054b6d9da6e93f1281fc7d91b))

## [1.0.4](https://github.com/theEvilReaper/DartPoet/compare/v1.0.3...v1.0.4) (2026-03-02)


### Bug Fixes

* **deps:** update dependency org.jetbrains:annotations to v26.1.0 ([#222](https://github.com/theEvilReaper/DartPoet/issues/222)) ([ad2436b](https://github.com/theEvilReaper/DartPoet/commit/ad2436b358ba64fb95433e34b15ac2d44ff0fdb2))

## [1.0.3](https://github.com/theEvilReaper/DartPoet/compare/v1.0.2...v1.0.3) (2026-02-16)


### Bug Fixes

* **deps:** update junit-framework monorepo to v6.0.3 ([#221](https://github.com/theEvilReaper/DartPoet/issues/221)) ([a4d5f28](https://github.com/theEvilReaper/DartPoet/commit/a4d5f28dbc67c011801db4bb28a3c0bb42b43b6b))

## [1.0.2](https://github.com/theEvilReaper/DartPoet/compare/v1.0.1...v1.0.2) (2026-02-12)


### Bug Fixes

* **maven:** Improve publishing ([f593091](https://github.com/theEvilReaper/DartPoet/commit/f5930915a4a37d3320453cd28c29537e524e6779))

## [1.0.1](https://github.com/theEvilReaper/DartPoet/compare/v1.0.0...v1.0.1) (2026-02-12)


### Bug Fixes

* **maven:** Update Maven coordinates for DartPoet ([b973236](https://github.com/theEvilReaper/DartPoet/commit/b97323625908374aa7235dce2f3aa05be5c88de1))

# 1.0.0 (2026-02-08)


### Bug Fixes

* **deps:** update dependency org.junit.jupiter:junit-jupiter-engine to v6.0.2 ([#206](https://github.com/theEvilReaper/DartPoet/issues/206)) ([0de868f](https://github.com/theEvilReaper/DartPoet/commit/0de868fe0c621fffd1ee3b1fa37d2be487ee92a3))
* **deps:** update junit-framework monorepo to v6.0.1 ([#191](https://github.com/theEvilReaper/DartPoet/issues/191)) ([5eb6ab3](https://github.com/theEvilReaper/DartPoet/commit/5eb6ab304040bbebb19840dd25bd1f7c56ae736d))


### Features

* add support for %N placeholders ([#208](https://github.com/theEvilReaper/DartPoet/issues/208)) ([59ef22d](https://github.com/theEvilReaper/DartPoet/commit/59ef22d71d26152067f82f91e89ab77e45ec0855))
* generalize parameter handling to avoid duplicated code ([#212](https://github.com/theEvilReaper/DartPoet/issues/212)) ([d2ba892](https://github.com/theEvilReaper/DartPoet/commit/d2ba89236d550ac7414af3272fe03d45e6cbb9ed))
* improve typedef structure and the writing of it ([#209](https://github.com/theEvilReaper/DartPoet/issues/209)) ([77722ce](https://github.com/theEvilReaper/DartPoet/commit/77722ce931ad5e0517361cb7f4d0d43f8e7e86fc))
